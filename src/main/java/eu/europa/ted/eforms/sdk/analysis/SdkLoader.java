package eu.europa.ted.eforms.sdk.analysis;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import jakarta.xml.bind.JAXBException;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.stream.StreamSource;
import javax.xml.xpath.XPathExpressionException;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.apache.ws.commons.schema.XmlSchemaCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import eu.europa.ted.eforms.sdk.SdkConstants.SdkResource;
import eu.europa.ted.eforms.sdk.analysis.domain.EFormsTrackableEntity;
import eu.europa.ted.eforms.sdk.analysis.domain.SvrlReport;
import eu.europa.ted.eforms.sdk.analysis.domain.XmlNotice;
import eu.europa.ted.eforms.sdk.analysis.domain.codelist.Codelist;
import eu.europa.ted.eforms.sdk.analysis.domain.codelist.CodelistsIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.enums.Language;
import eu.europa.ted.eforms.sdk.analysis.domain.field.Field;
import eu.europa.ted.eforms.sdk.analysis.domain.field.FieldsAndNodes;
import eu.europa.ted.eforms.sdk.analysis.domain.field.XmlStructureNode;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityComposition;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityHierarchy;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityProperties;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdDataTypes;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdField;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdFields;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdNode;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdNodes;
import eu.europa.ted.eforms.sdk.analysis.domain.label.Label;
import eu.europa.ted.eforms.sdk.analysis.domain.label.LanguageFileInfo;
import eu.europa.ted.eforms.sdk.analysis.domain.label.TranslationsIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.noticetype.NoticeSubTypeForIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.noticetype.NoticeType;
import eu.europa.ted.eforms.sdk.analysis.domain.noticetype.NoticeTypeSdk;
import eu.europa.ted.eforms.sdk.analysis.domain.noticetype.NoticeTypesForIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.schematron.SchematronFile;
import eu.europa.ted.eforms.sdk.analysis.domain.view.index.TedefoViewTemplateIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.view.index.TedefoViewTemplatesIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.xml.CodeList;
import eu.europa.ted.eforms.sdk.analysis.domain.xml.Identification;
import eu.europa.ted.eforms.sdk.analysis.domain.xml.Properties;
import eu.europa.ted.eforms.sdk.analysis.domain.xml.SimpleCodeList.Row;
import eu.europa.ted.eforms.sdk.analysis.domain.xml.SimpleCodeList.Row.Value;
import eu.europa.ted.eforms.sdk.analysis.domain.validation.FwdDependencies;
import eu.europa.ted.eforms.sdk.analysis.util.SchematronParser;
import eu.europa.ted.eforms.sdk.analysis.util.XmlDataExtractor;
import eu.europa.ted.eforms.sdk.analysis.util.XmlParser;

public class SdkLoader implements SdkContentSource {
  private static final Logger logger = LoggerFactory.getLogger(SdkLoader.class);

  // Not in SdkResource, as it is not useful when you use the SDK in an app
  public static final Path EXAMPLE_NOTICES = Path.of("examples", "notices");
  public static final Path EXAMPLE_REPORTS = Path.of("examples", "reports");
  public static final Path SCHEMATRONS_DYNAMIC = Path.of("schematrons", "dynamic");
  public static final Path SCHEMATRONS_STATIC = Path.of("schematrons", "static");
  
  private final Path sdkFolder;
  private final ObjectMapper objectMapper;

  public SdkLoader(Path sdkFolder) {
    Validate.notNull(sdkFolder, "Undefined SDK folder");
    Validate.isTrue(Files.isDirectory(sdkFolder),
        MessageFormat.format("SDK folder [{0}] does not exist or is not a folder", sdkFolder));

    this.sdkFolder = sdkFolder;

    objectMapper = createObjectMapper();
  }

  private ObjectMapper createObjectMapper() {
    logger.debug("Initialising object mapper");

    // The SDK files are read into the domain classes with the defaults of Jackson 2. Jackson 3
    // changed several of them; in particular it no longer fills a collection through its getter
    // (USE_GETTERS_AS_SETTERS), which the domain classes rely on. Jackson 3 finds java.time itself.
    // Only properties with a value that is neither null nor empty are included.
    return JsonMapper.builderWithJackson2Defaults()
        .findAndAddModules()
        .changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(Include.NON_EMPTY))
        .build();
  }

  private <T> T loadJsonFile(Class<T> clazz, Path jsonFilePath) throws IOException {
    logger.debug("Loading contents of type [{} from JSON file [{}]", clazz.getName(), jsonFilePath);

    if (!Files.isRegularFile(jsonFilePath)) {
      throw new FileNotFoundException(jsonFilePath.toString());
    }

    logger.debug("Getting data from JSON file [{}]", jsonFilePath);

    final T result;
    try {
      result = objectMapper.readValue(jsonFilePath.toFile(), clazz);
    } catch (final JacksonException e) {
      // Jackson 3 reports a reading failure with an unchecked exception; report it as before.
      throw new IOException(
          MessageFormat.format("Cannot read JSON file [{0}]: {1}", jsonFilePath, e.getMessage()), e);
    }
    Validate.notNull(result,
        MessageFormat.format("No data was loaded from JSON file [{0}]", jsonFilePath));

    return result;
  }

  private XmlStructureNode findNode(String nodeId, List<XmlStructureNode> nodes) {
    if (nodes == null) {
      return null;
    }

    // Tolerate a dangling parent reference: return null instead of throwing, so the rules that
    // check for a missing parent node ("Every node/field parent ID corresponds to an existing
    // node") can report it, rather than the whole analysis aborting before any rule runs.
    return nodes.stream()
        .filter((XmlStructureNode n) -> n.getId().equals(nodeId))
        .findFirst()
        .orElse(null);
  }

  @Override
  public SourceKind getSourceKind() {
    return SourceKind.FILE;
  }

  public EFormsTrackableEntity getFieldsAndNodesMetadata() throws IOException {
    // Load fields.json but keep only the metadata, not the fields and nodes
    EFormsTrackableEntity metadata = loadJsonFile(FieldsAndNodes.class,
        Path.of(sdkFolder.toString(), SdkResource.FIELDS_JSON.getPath().toString()));

    return metadata;
  }

  public FieldsAndNodes getFieldsAndNodes() throws IOException {
    FieldsAndNodes fieldsAndNodes = loadJsonFile(FieldsAndNodes.class,
        Path.of(sdkFolder.toString(), SdkResource.FIELDS_JSON.getPath().toString()));

    fieldsAndNodes.getNodes().forEach((XmlStructureNode node) -> {
      if (StringUtils.isNotEmpty(node.getParentId())) {
        node.setParent(findNode(node.getParentId(), fieldsAndNodes.getNodes()));
      }
    });

    fieldsAndNodes.getFields().forEach((Field field) -> {
      if (StringUtils.isNotEmpty(field.getParentNodeId())) {
        field.setParentNode(findNode(field.getParentNodeId(), fieldsAndNodes.getNodes()));
      }
    });

    return fieldsAndNodes;
  }

  /**
   * Like {@link #loadJsonFile(Class, Path)}, but a missing file yields a fresh, empty instance
   * instead of throwing. Used for the SDK 2 "fwd" files (TEDEFO-5457): an SDK 1 folder has no
   * {@code fields/fwd} directory at all, and that is not an error, only the absence of content
   * that only the SDK-2-tagged rules over it ever expect to find.
   */
  private <T> T loadJsonFileOrEmpty(final Class<T> clazz, final Path jsonFilePath)
      throws IOException {
    if (!Files.isRegularFile(jsonFilePath)) {
      try {
        return clazz.getDeclaredConstructor().newInstance();
      } catch (final ReflectiveOperationException e) {
        throw new IOException(MessageFormat.format(
            "Cannot create an empty instance of [{0}] for the missing file [{1}]", clazz.getName(),
            jsonFilePath), e);
      }
    }

    return loadJsonFile(clazz, jsonFilePath);
  }

  private FwdNode findFwdNode(String nodeId, List<FwdNode> nodes) {
    if (nodes == null) {
      return null;
    }

    // Tolerate a dangling parent reference, same as findNode(): return null instead of throwing,
    // so the "parent exists" rule can report it rather than aborting the whole analysis.
    return nodes.stream()
        .filter((FwdNode n) -> n.getId().equals(nodeId))
        .findFirst()
        .orElse(null);
  }

  public FwdFields getFwdFields() throws IOException {
    final FwdFields fwdFields = loadJsonFileOrEmpty(FwdFields.class, Path.of(sdkFolder.toString(),
        SdkResource.FIELDS_FWD_FIELDS_JSON.getPath().toString()));

    // TEDEFO-5441: wire each field's parentNode the same way getFieldsAndNodes() wires
    // Field.parentNode, so rules that need it (e.g. xpath-vs-parent consistency) can be ported to
    // the fwd facts. fields/fwd/fields.json and fields/fwd/nodes.json are separate files, so this
    // reads the nodes file too; getFwdNodes() already tolerates a missing fwd folder.
    final List<FwdNode> fwdNodes = getFwdNodes().getNodes();
    fwdFields.getFields().forEach((FwdField field) -> {
      if (StringUtils.isNotEmpty(field.getParentNodeId())) {
        field.setParentNode(findFwdNode(field.getParentNodeId(), fwdNodes));
      }
    });

    return fwdFields;
  }

  public FwdNodes getFwdNodes() throws IOException {
    final FwdNodes fwdNodes = loadJsonFileOrEmpty(FwdNodes.class, Path.of(sdkFolder.toString(),
        SdkResource.FIELDS_FWD_NODES_JSON.getPath().toString()));

    // TEDEFO-5441: wire each node's parent the same way getFieldsAndNodes() wires
    // XmlStructureNode.parent, needed for the xpath-vs-parent consistency rule and for an
    // ancestor/cycle walk over fwd nodes.
    fwdNodes.getNodes().forEach((FwdNode node) -> {
      if (StringUtils.isNotEmpty(node.getParentId())) {
        node.setParent(findFwdNode(node.getParentId(), fwdNodes.getNodes()));
      }
    });

    return fwdNodes;
  }

  public FwdDataTypes getFwdDataTypes() throws IOException {
    return loadJsonFileOrEmpty(FwdDataTypes.class, Path.of(sdkFolder.toString(),
        SdkResource.FIELDS_FWD_DATA_TYPES.getPath().toString()));
  }

  public FwdBusinessEntityHierarchy getFwdBusinessEntityHierarchy() throws IOException {
    return loadJsonFileOrEmpty(FwdBusinessEntityHierarchy.class, Path.of(sdkFolder.toString(),
        SdkResource.FIELDS_FWD_BUSINESS_ENTITY_HIERARCHY.getPath().toString()));
  }

  public FwdBusinessEntityProperties getFwdBusinessEntityProperties() throws IOException {
    return loadJsonFileOrEmpty(FwdBusinessEntityProperties.class, Path.of(sdkFolder.toString(),
        SdkResource.FIELDS_FWD_BUSINESS_ENTITY_PROPERTIES.getPath().toString()));
  }

  public FwdBusinessEntityComposition getFwdBusinessEntityComposition() throws IOException {
    return loadJsonFileOrEmpty(FwdBusinessEntityComposition.class, Path.of(sdkFolder.toString(),
        SdkResource.FIELDS_FWD_BUSINESS_ENTITY_COMPOSITION.getPath().toString()));
  }

  public FwdDependencies getFwdDependencies() throws IOException {
    final FwdDependencies dependencies = loadJsonFileOrEmpty(FwdDependencies.class,
        Path.of(sdkFolder.toString(), SdkResource.VALIDATION_DEPENDENCIES_JSON.getPath().toString()));

    // dependencies.json does not say, per entry, whether it describes a field or a node — only
    // which top-level array it is in. Stamp it here so FwdDependencyFact can expose it.
    dependencies.getFields().forEach(entry -> entry.setEntryKind("field"));
    dependencies.getNodes().forEach(entry -> entry.setEntryKind("node"));

    return dependencies;
  }

  public Set<NoticeType> getNoticeTypes() throws IOException {
    final Set<NoticeType> result = new HashSet<>();

    final NoticeTypesForIndex noticeTypesForIndex = getNoticeTypesForIndex();

    for (NoticeSubTypeForIndex noticeSubType : noticeTypesForIndex.getNoticeSubTypes()) {
      try {
        result.add(
            new NoticeType(noticeSubType,
                getNoticeTypeSdk(noticeSubType.getSubTypeId(), sdkFolder)));
      } catch (final FileNotFoundException e) {
        // An indexed subtype has no definition file: load the rest and let the rule
        // "All expected notice subtypes are present" report the missing definition, rather
        // than aborting the whole analysis before any rule runs.
        logger.debug("Notice subtype [{}] has no definition file; it will be reported as missing",
            noticeSubType.getSubTypeId());
      }
    }

    return result;
  }

  public NoticeTypesForIndex getNoticeTypesForIndex() throws IOException {
    return loadJsonFile(NoticeTypesForIndex.class,
        Path.of(sdkFolder.toString(), SdkResource.NOTICE_TYPES_JSON.getPath().toString()));
  }

  public NoticeTypeSdk getNoticeTypeSdk(String noticeId, Path sdkFolder) throws IOException {
    return loadJsonFile(NoticeTypeSdk.class, Path.of(sdkFolder.toString(),
        SdkResource.NOTICE_TYPES.getPath().toString(), MessageFormat.format("{0}.json", noticeId)));
  }

  public TranslationsIndex getTranslationsIndex() throws IOException {
    return loadJsonFile(TranslationsIndex.class,
        Path.of(sdkFolder.toString(), SdkResource.TRANSLATIONS_JSON.getPath().toString()));
  }

  public Set<Label> getLabels()
      throws IOException, JAXBException, SAXException, ParserConfigurationException {
    final Map<String, Label> labels = new HashMap<>();

    Properties translationProperties = null;

    TranslationsIndex translationsIndex = getTranslationsIndex();

    for (LanguageFileInfo info : translationsIndex.getFiles()) {
      Path path = Path.of(sdkFolder.toString(),
          SdkResource.TRANSLATIONS.getPath().toString(),
          info.getFilename());
      if (!Files.isDirectory(path)) {
        translationProperties = XmlParser.loadXmlFile(Properties.class, path);

        Language language = Language.valueOf(
            path.getFileName().toString().replaceAll("^.*?_(.*?).xml$", "$1").toUpperCase());

        translationProperties.getEntry().stream().forEach(e -> {
          Label label = labels.computeIfAbsent(e.getKey(), k -> new Label(k));
          label.addTranslation(language, e.getValue());
        });          
      }
    }

    return new HashSet<>(labels.values());
  }

  public TedefoViewTemplatesIndex getViewTemplatesIndex() throws IOException {
    return loadJsonFile(TedefoViewTemplatesIndex.class,
        Path.of(sdkFolder.toString(), SdkResource.VIEW_TEMPLATES_JSON.getPath().toString()));
  }

  public Set<TedefoViewTemplateIndex> getViewTemplates() throws IOException {
    return new HashSet<>(getViewTemplatesIndex().getViewTemplates());
  }

  public Set<Codelist> getCodelists()
      throws IOException, JAXBException, SAXException, ParserConfigurationException {
    final Set<Codelist> result = new HashSet<>();

    CodeList codelistXmlPojo = null;

    DirectoryStream.Filter<Path> filter = new DirectoryStream.Filter<Path>() {
      public boolean accept(Path file) throws IOException {
        // Only load *.gc files
        return file.getFileName().toString().endsWith(".gc");
      }
    };

    try (DirectoryStream<Path> dirStream = Files.newDirectoryStream(
        Path.of(sdkFolder.toString(), SdkResource.CODELISTS.getPath().toString()), filter)) {

      for (Path path : dirStream) {
        if (!Files.isDirectory(path)) {
          codelistXmlPojo = XmlParser.loadXmlFile(CodeList.class, path);

          final Codelist codelist = new Codelist();

          codelist.setFilename(path.getFileName().toString());

          codelist.setId(codelistXmlPojo
              .getIdentification()
              .getLongName().stream()
              .filter((Identification.LongName longName) -> longName.getIdentifier() == null)
              .findFirst()
              .get()
              .getValue());

          codelistXmlPojo
              .getIdentification()
              .getLongName().stream()
              .filter(longName -> "eFormsParentId".equals(longName.getIdentifier()))
              .findFirst()
              .ifPresent(l -> codelist.setParentId(l.getValue()));

          codelist.setCodes(codelistXmlPojo
              .getSimpleCodeList()
              .getRow().stream()
              .map((Row row) -> row.getValue().stream()
                  .filter((Value rowValue) -> rowValue.getColumnRef().equals("code"))
                  .map(Value::getSimpleValue).findFirst()
                  .get())
              .collect(Collectors.toList()));

          codelist.setColumnDefinitions(codelistXmlPojo.getColumnSet().getColumn());

          codelist.setRows(codelistXmlPojo.getSimpleCodeList().getRow());

          result.add(codelist);
        }
      }
    }

    return result;
  }

  public CodelistsIndex getCodelistsIndex() throws IOException {
    return loadJsonFile(CodelistsIndex.class,
        Path.of(sdkFolder.toString(), SdkResource.CODELISTS_JSON.getPath().toString()));
  }

  public Set<XmlNotice> getXmlNotices()
      throws IOException, ParserConfigurationException, SAXException, XPathExpressionException {
    final Set<XmlNotice> result = new HashSet<>();

    try (DirectoryStream<Path> dirStream =
        Files.newDirectoryStream(Path.of(sdkFolder.toString(), EXAMPLE_NOTICES.toString()))) {

      for (Path path : dirStream) {
        if (!Files.isDirectory(path)) {
          XmlNotice xmlNotice = XmlDataExtractor.loadXmlNoticeFile(path);

          result.add(xmlNotice);
        }
      }
    }

    return result;
  }

  public Set<SvrlReport> getSvrlReports()
      throws IOException, SAXException, ParserConfigurationException, XPathExpressionException {
    final Set<SvrlReport> result = new HashSet<>();

    try (DirectoryStream<Path> dirStream =
        Files.newDirectoryStream(Path.of(sdkFolder.toString(), EXAMPLE_REPORTS.toString()))) {

      for (Path path : dirStream) {
        if (!Files.isDirectory(path)) {
          SvrlReport svrlReport = XmlDataExtractor.loadSvrlReportFile(path);

          result.add(svrlReport);
        }
      }
    }

    return result;
  }

  public XmlSchemaCollection getXmlSchemas() throws IOException {
    XmlSchemaCollection schemaCol = new XmlSchemaCollection();

    try (DirectoryStream<Path> dirStream = Files.newDirectoryStream(
        Path.of(sdkFolder.toString(), SdkResource.SCHEMAS_MAINDOC.getPath().toString()))) {

      for (Path path : dirStream) {
        if (!Files.isDirectory(path)) {
          schemaCol.read(new StreamSource(path.toFile()));
        }
      }
    }

    return schemaCol;
  }

  public List<Path> getSchematronFilesPaths() {
    String startFile = "complete-validation.sch";

    return List.of(
        sdkFolder.resolve(SCHEMATRONS_DYNAMIC).resolve(startFile),
        sdkFolder.resolve(SCHEMATRONS_STATIC).resolve(startFile));
  }

  public Set<SchematronFile> getSchematronFiles() {
    final Set<SchematronFile> result = new HashSet<>();
    for (Path file : getSchematronFilesPaths()) {
      final SchematronFile schematronFile = SchematronParser.loadSchematronFile(file);
      // A file that is not well-formed XML (or that includes one that is not) cannot be parsed into a
      // fact. The SchematronValidator already reports that as a finding, so we skip it here rather
      // than wrap a null in a fact and let the structural drools rules fail on it.
      if (schematronFile != null) {
        result.add(schematronFile);
      }
    }

    return result;
  }
}
