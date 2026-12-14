package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import eu.europa.ted.eforms.sdk.analysis.domain.field.BooleanProperty;
import eu.europa.ted.eforms.sdk.analysis.domain.field.CodeListProperty;
import eu.europa.ted.eforms.sdk.analysis.domain.field.RangeNumericProperty;
import eu.europa.ted.eforms.sdk.analysis.domain.field.StringProperty;
import eu.europa.ted.eforms.sdk.analysis.domain.field.XmlElementPosition;

/**
 * A field of {@code fields/fwd/fields.json} (TEDEFO-5457): the SDK 2 forward-compatible field
 * format, kept as its own domain class rather than reusing {@link
 * eu.europa.ted.eforms.sdk.analysis.domain.field.Field} (the {@code fields/fields.json} shape),
 * because the two JSON shapes differ in ways that are not just renames:
 * <ul>
 * <li>{@code repeatable} is a plain boolean here, an object (with per-notice-type constraints) in
 * {@code fields/fields.json}.
 * <li>{@code disclosureControl} replaces {@code privacy}; {@code identifiedBusinessEntityId}
 * replaces {@code businessEntityId}.
 * <li>There is no {@code presetValue}, {@code idScheme}, {@code idSchemes} or {@code schemeName}:
 * {@code calculatedValue} (an EFX expression) is the only value-producing property.
 * </ul>
 * Letting the two classes evolve independently also keeps a change to one file's shape from
 * silently breaking the other's rules (the two files are produced by different exporters and are
 * not guaranteed to change in lockstep).
 */
@JsonPropertyOrder({"id", "parentNodeId", "name", "btId",
    "xpathAbsolute", "xpathRelative", "xsdSequenceOrder",
    "type",
    "attributeName", "attributeOf", "attributes",
    "dateFieldId", "timeFieldId",
    "calculatedValue", "identifiedBusinessEntityId", "referencedBusinessEntityIds",
    "legalType", "maxLength",
    "disclosureControl", "repeatable", "forbidden", "mandatory", "pattern", "numericRange",
    "codelist", "assert"})
public class FwdField implements Serializable {
  private static final long serialVersionUID = 1L;

  private String id;

  /** It can be null if there is no parent. */
  private String parentNodeId;

  /**
   * Not part of the JSON: the {@link FwdNode} (from {@code fields/fwd/nodes.json}) whose id is
   * {@link #parentNodeId}, wired by {@link
   * eu.europa.ted.eforms.sdk.analysis.SdkLoader#getFwdFields()} the same way {@code
   * Field.parentNode} is wired for {@code fields/fields.json} (TEDEFO-5441). {@code null} until
   * wired, or if {@link #parentNodeId} does not resolve to an existing node.
   */
  private FwdNode parentNode;

  private String name;
  private String btId;
  private String xpathAbsolute;
  private String xpathRelative;

  private List<XmlElementPosition> xsdSequenceOrder;

  private String type;
  private String attributeOf;
  private String attributeName;
  private List<String> attributes;

  private String dateFieldId;
  private String timeFieldId;

  /** EFX expression computing the value of the field; replaces SDK 1's {@code presetValue}. */
  private String calculatedValue;

  private String identifiedBusinessEntityId;
  private List<String> referencedBusinessEntityIds;

  private String legalType;
  private Integer maxLength;

  private DisclosureControl disclosureControl;

  /** Plain boolean here, unlike the {@code BooleanProperty} object of {@code fields/fields.json}. */
  private boolean repeatable;

  private BooleanProperty forbidden;
  private BooleanProperty mandatory;

  private StringProperty pattern;
  private RangeNumericProperty numericRange;
  private CodeListProperty codelist;

  @JsonProperty("assert")
  private StringProperty assertion;

  public String getId() {
    return this.id;
  }

  public void setId(final String id) {
    this.id = id;
  }

  public String getParentNodeId() {
    return this.parentNodeId;
  }

  public void setParentNodeId(final String parentNodeId) {
    this.parentNodeId = parentNodeId;
  }

  public FwdNode getParentNode() {
    return this.parentNode;
  }

  public void setParentNode(final FwdNode parentNode) {
    this.parentNode = parentNode;
  }

  public String getName() {
    return this.name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getBtId() {
    return this.btId;
  }

  public void setBtId(final String btId) {
    this.btId = btId;
  }

  public String getXpathAbsolute() {
    return this.xpathAbsolute;
  }

  public void setXpathAbsolute(final String xpathAbsolute) {
    this.xpathAbsolute = xpathAbsolute;
  }

  public String getXpathRelative() {
    return this.xpathRelative;
  }

  public void setXpathRelative(final String xpathRelative) {
    this.xpathRelative = xpathRelative;
  }

  public List<XmlElementPosition> getXsdSequenceOrder() {
    return this.xsdSequenceOrder;
  }

  public void setXsdSequenceOrder(final List<XmlElementPosition> xsdSequenceOrder) {
    this.xsdSequenceOrder = xsdSequenceOrder;
  }

  public String getType() {
    return this.type;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public String getAttributeOf() {
    return this.attributeOf;
  }

  public void setAttributeOf(final String attributeOf) {
    this.attributeOf = attributeOf;
  }

  public String getAttributeName() {
    return this.attributeName;
  }

  public void setAttributeName(final String attributeName) {
    this.attributeName = attributeName;
  }

  public List<String> getAttributes() {
    return this.attributes;
  }

  public void setAttributes(final List<String> attributes) {
    this.attributes = attributes;
  }

  public String getDateFieldId() {
    return this.dateFieldId;
  }

  public void setDateFieldId(final String dateFieldId) {
    this.dateFieldId = dateFieldId;
  }

  public String getTimeFieldId() {
    return this.timeFieldId;
  }

  public void setTimeFieldId(final String timeFieldId) {
    this.timeFieldId = timeFieldId;
  }

  public String getCalculatedValue() {
    return this.calculatedValue;
  }

  public void setCalculatedValue(final String calculatedValue) {
    this.calculatedValue = calculatedValue;
  }

  public String getIdentifiedBusinessEntityId() {
    return this.identifiedBusinessEntityId;
  }

  public void setIdentifiedBusinessEntityId(final String identifiedBusinessEntityId) {
    this.identifiedBusinessEntityId = identifiedBusinessEntityId;
  }

  public List<String> getReferencedBusinessEntityIds() {
    return this.referencedBusinessEntityIds;
  }

  public void setReferencedBusinessEntityIds(final List<String> referencedBusinessEntityIds) {
    this.referencedBusinessEntityIds = referencedBusinessEntityIds;
  }

  public String getLegalType() {
    return this.legalType;
  }

  public void setLegalType(final String legalType) {
    this.legalType = legalType;
  }

  public Integer getMaxLength() {
    return this.maxLength;
  }

  public void setMaxLength(final Integer maxLength) {
    this.maxLength = maxLength;
  }

  public DisclosureControl getDisclosureControl() {
    return this.disclosureControl;
  }

  public void setDisclosureControl(final DisclosureControl disclosureControl) {
    this.disclosureControl = disclosureControl;
  }

  public boolean isRepeatable() {
    return this.repeatable;
  }

  public void setRepeatable(final boolean repeatable) {
    this.repeatable = repeatable;
  }

  public BooleanProperty getForbidden() {
    return this.forbidden;
  }

  public void setForbidden(final BooleanProperty forbidden) {
    this.forbidden = forbidden;
  }

  public BooleanProperty getMandatory() {
    return this.mandatory;
  }

  public void setMandatory(final BooleanProperty mandatory) {
    this.mandatory = mandatory;
  }

  public StringProperty getPattern() {
    return this.pattern;
  }

  public void setPattern(final StringProperty pattern) {
    this.pattern = pattern;
  }

  public RangeNumericProperty getNumericRange() {
    return this.numericRange;
  }

  public void setNumericRange(final RangeNumericProperty numericRange) {
    this.numericRange = numericRange;
  }

  public CodeListProperty getCodelist() {
    return this.codelist;
  }

  public void setCodelist(final CodeListProperty codelist) {
    this.codelist = codelist;
  }

  public StringProperty getAssertion() {
    return this.assertion;
  }

  public void setAssertion(final StringProperty assertion) {
    this.assertion = assertion;
  }
}
