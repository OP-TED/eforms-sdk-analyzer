package eu.europa.ted.eforms.sdk.analysis;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import eu.europa.ted.eforms.sdk.SdkConstants.SdkResource;
import eu.europa.ted.eforms.sdk.SdkSymbolResolver;
import eu.europa.ted.eforms.sdk.SdkVersion;
import eu.europa.ted.eforms.sdk.component.SdkComponent;
import eu.europa.ted.eforms.sdk.component.SdkComponentType;
import eu.europa.ted.eforms.sdk.entity.SdkNode;
import eu.europa.ted.eforms.sdk.repository.SdkBusinessEntityRepository;
import eu.europa.ted.eforms.sdk.repository.SdkFieldRepository;
import eu.europa.ted.eforms.sdk.repository.SdkNodeRepository;
import eu.europa.ted.eforms.sdk.repository.SdkRepositoryFactory;

@SdkComponent(versions = { "1", "2" }, componentType = SdkComponentType.SYMBOL_RESOLVER,
    qualifier = SdkAnalyzerSymbolResolver.QUALIFIER)
public class SdkAnalyzerSymbolResolver extends SdkSymbolResolver {
  public static final String QUALIFIER = "analyzer";

  private static final Logger logger = LoggerFactory.getLogger(SdkAnalyzerSymbolResolver.class);

  private final boolean readOnly;
  private final String businessEntityError;

  /**
   * @param sdkVersion the version of the SDK
   * @param sdkFolder the folder of the SDK to analyse, which holds its fields, codelists and
   *        notice-types folders. Unlike the base class, which takes the root SDK folder with one
   *        folder per SDK version, this resolver reads one SDK from its own folder.
   * @throws InstantiationException if the SDK cannot be read for this SDK version
   */
  public SdkAnalyzerSymbolResolver(String sdkVersion, Path sdkFolder)
      throws InstantiationException {
    this(new FieldMetadata(new SdkVersion(sdkVersion), sdkFolder), sdkFolder);
  }

  private SdkAnalyzerSymbolResolver(final FieldMetadata metadata, final Path folder)
      throws InstantiationException {
    super(metadata.nodes, metadata.fields,
        SdkRepositoryFactory.getSdkCodelistRepositoryFromFolder(metadata.version, folder),
        SdkRepositoryFactory.getSdkNoticeTypeRepositoryFromFolder(metadata.version, folder),
        SdkRepositoryFactory.getSdkDataTypeRepositoryFromFolder(metadata.version, folder),
        metadata.entities);
    this.businessEntityError = metadata.error;
    // Resolve the lazy Notice reference before workers share the resolver.
    if (metadata.entities != null) {
      this.getTypeOfEntityProperty("notice");
    }
    this.readOnly = this.prewarm(folder);
  }

  public boolean isReadOnly() {
    return this.readOnly;
  }

  /** A problem with the business entity files leaves the field and node repositories usable. */
  public Optional<String> getBusinessEntityError() {
    return Optional.ofNullable(this.businessEntityError);
  }

  private static final class FieldMetadata {
    final SdkVersion version;
    final SdkNodeRepository nodes;
    final SdkFieldRepository fields;
    final SdkBusinessEntityRepository entities;
    final String error;

    FieldMetadata(final SdkVersion version, final Path folder) throws InstantiationException {
      this.version = version;
      this.nodes = SdkRepositoryFactory.getSdkNodeRepositoryFromFolder(version, folder);
      this.fields = SdkRepositoryFactory.getSdkFieldRepositoryFromFolder(version, folder, this.nodes);

      // Some early SDKs and field-only inputs have none of the three business entity files.
      SdkBusinessEntityRepository loaded = null;
      String failure = null;
      if ("2".equals(version.getMajor())
          && (Files.exists(folder.resolve(SdkResource.FIELDS_FWD_BUSINESS_ENTITY_HIERARCHY.getPath()))
              || Files.exists(folder.resolve(SdkResource.FIELDS_FWD_BUSINESS_ENTITY_PROPERTIES.getPath()))
              || Files.exists(folder.resolve(SdkResource.FIELDS_FWD_BUSINESS_ENTITY_COMPOSITION.getPath())))) {
        try {
          loaded = SdkRepositoryFactory.getSdkBusinessEntityRepositoryFromFolder(version, folder, this.fields, this.nodes);
        } catch (final InstantiationException e) {
          logger.warn("Cannot load business entities from [{}]", folder, e);
          failure = e.getMessage();
        }
      }
      this.entities = loaded;
      this.error = failure;
    }
  }

  private boolean prewarm(final Path folder) {
    final Set<String> ids = readCodelistIds(folder);
    if (ids.isEmpty()) {
      logger.warn("Could not enumerate codelist ids; EFX validation will run single-threaded");
      return false;
    }
    try {
      this.nodeById.values().forEach(SdkNode::getAncestry);
      this.getRootNodeId();
      ids.forEach(this.codelistById::get);
      // A plain snapshot never tries to load a missing codelist on another thread.
      this.codelistById = new HashMap<>(this.codelistById);
      return true;
    } catch (final RuntimeException e) {
      logger.warn("Could not prepare the SDK for parallel validation. Using one thread.", e);
      return false;
    }
  }

  /** The ids of every codelist, read from {@code codelists.json}; empty if it cannot be read. */
  private static Set<String> readCodelistIds(final Path sdkFolder) {
    final Path indexPath =
        Path.of(sdkFolder.toString(), SdkResource.CODELISTS_JSON.getPath().toString());
    if (!Files.isReadable(indexPath)) {
      return Set.of();
    }
    try {
      // Read with the defaults of Jackson 2, as the eForms Core Library reads the same file.
      final JsonNode root =
          JsonMapper.builderWithJackson2Defaults().build().readTree(indexPath.toFile());
      final Set<String> ids = new HashSet<>();
      root.path("codelists").forEach(entry -> {
        final String id = entry.path("id").asString(null);
        if (id != null && !id.isBlank()) {
          ids.add(id);
        }
      });
      return ids;
    } catch (final JacksonException e) {
      logger.warn("Failed to read codelist ids from [{}]: {}", indexPath, e.getMessage());
      return Set.of();
    }
  }
}
