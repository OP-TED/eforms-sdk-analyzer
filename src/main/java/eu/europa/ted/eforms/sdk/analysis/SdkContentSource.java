package eu.europa.ted.eforms.sdk.analysis;

import java.io.IOException;
import java.util.Set;
import jakarta.xml.bind.JAXBException;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;
import org.xml.sax.SAXException;

import eu.europa.ted.eforms.sdk.analysis.domain.EFormsTrackableEntity;
import eu.europa.ted.eforms.sdk.analysis.domain.SvrlReport;
import eu.europa.ted.eforms.sdk.analysis.domain.XmlNotice;
import eu.europa.ted.eforms.sdk.analysis.domain.codelist.Codelist;
import eu.europa.ted.eforms.sdk.analysis.domain.codelist.CodelistsIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.field.FieldsAndNodes;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityComposition;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityHierarchy;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityProperties;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdDataTypes;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdFields;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdNodes;
import eu.europa.ted.eforms.sdk.analysis.domain.label.Label;
import eu.europa.ted.eforms.sdk.analysis.domain.label.TranslationsIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.noticetype.NoticeType;
import eu.europa.ted.eforms.sdk.analysis.domain.noticetype.NoticeTypesForIndex;
import eu.europa.ted.eforms.sdk.analysis.domain.schematron.SchematronFile;
import eu.europa.ted.eforms.sdk.analysis.domain.validation.FwdDependencies;
import eu.europa.ted.eforms.sdk.analysis.domain.view.index.TedefoViewTemplatesIndex;

/**
 * Abstraction over a source of eForms SDK content that the analyzer can consume.
 * The default implementation is {@link SdkLoader}, which reads from the file
 * system. Alternative implementations (e.g. backed by a metadata database) let
 * callers run the analyzer's checks against content that does not yet exist as
 * an exported SDK on disk.
 */
public interface SdkContentSource {

  /**
   * The kind of source backing this implementation. Drives the rule
   * applicability framework: rules tagged for one source kind only (e.g.
   * file-only checks of schema locations or filenames) are skipped when the
   * source kind does not match.
   *
   * <p>Implementations declare their nature; callers do not. This makes
   * mismatch structurally impossible.
   */
  SourceKind getSourceKind();

  EFormsTrackableEntity getFieldsAndNodesMetadata() throws IOException;

  FieldsAndNodes getFieldsAndNodes() throws IOException;

  Set<NoticeType> getNoticeTypes() throws IOException;

  NoticeTypesForIndex getNoticeTypesForIndex() throws IOException;

  TranslationsIndex getTranslationsIndex() throws IOException;

  Set<Label> getLabels()
      throws IOException, JAXBException, SAXException, ParserConfigurationException;

  TedefoViewTemplatesIndex getViewTemplatesIndex() throws IOException;

  Set<Codelist> getCodelists()
      throws IOException, JAXBException, SAXException, ParserConfigurationException;

  CodelistsIndex getCodelistsIndex() throws IOException;

  Set<XmlNotice> getXmlNotices()
      throws IOException, ParserConfigurationException, SAXException, XPathExpressionException;

  Set<SvrlReport> getSvrlReports()
      throws IOException, SAXException, ParserConfigurationException, XPathExpressionException;

  Set<SchematronFile> getSchematronFiles();

  /*
   * TEDEFO-5457: the seven getters below expose the SDK 2 "fwd" metadata files (fields/fwd/*.json
   * and validation/dependencies.json) as their own content, separate from getFieldsAndNodes()
   * (fields/fields.json, which stays in the SDK 1 shape even for an SDK 2).
   *
   * These are deliberately plain abstract methods, NOT default methods returning an empty value.
   * A default method would let every implementation other than SdkLoader silently inherit "no fwd
   * content" forever, including a future SdkContentSource that genuinely has this data to offer —
   * nothing would ever force that implementer to notice the gap. Making them abstract means the
   * compiler breaks every other implementation of this interface the moment these methods are
   * added, so each one is forced to make an explicit, visible choice (even if, today, that choice
   * is "return an empty value, this source has nothing to give"). That is intentional short-term
   * pain for mdm-lib's SdkContentSource implementations (EmdSdkContentSource,
   * FileBackedAsDatabaseSource, FastLabelContentSource in eforms-metadata-manager) in exchange for
   * never silently forgetting to implement this when a non-file source eventually can.
   *
   * SdkLoader itself tolerates a missing fwd file or folder by returning an empty wrapper rather
   * than throwing: an SDK 1 folder has no fields/fwd directory at all, and that must not be an
   * error — only the @sdkMajor(2) rules over this content are expected to ever find rows in these
   * stores.
   */

  FwdFields getFwdFields() throws IOException;

  FwdNodes getFwdNodes() throws IOException;

  FwdDataTypes getFwdDataTypes() throws IOException;

  FwdBusinessEntityHierarchy getFwdBusinessEntityHierarchy() throws IOException;

  FwdBusinessEntityProperties getFwdBusinessEntityProperties() throws IOException;

  FwdBusinessEntityComposition getFwdBusinessEntityComposition() throws IOException;

  FwdDependencies getFwdDependencies() throws IOException;
}
