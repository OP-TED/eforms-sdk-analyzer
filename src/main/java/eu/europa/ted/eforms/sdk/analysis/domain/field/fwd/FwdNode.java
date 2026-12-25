package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.List;
import eu.europa.ted.eforms.sdk.analysis.domain.field.XmlElementPosition;

/**
 * A node of {@code fields/fwd/nodes.json} (TEDEFO-5457), the SDK 2 forward-compatible node
 * format. Kept separate from {@link eu.europa.ted.eforms.sdk.analysis.domain.field.XmlStructureNode}
 * (the {@code fields/fields.json} shape) for the same reason as {@link FwdField} vs. {@code Field}:
 * the two JSON shapes are produced independently and should not be forced to share one class.
 */
public class FwdNode implements Serializable {
  private static final long serialVersionUID = 1L;

  private String id;
  private String parentId;
  private List<XmlElementPosition> xsdSequenceOrder;
  private boolean repeatable;
  private String businessEntityId;
  private String identifierFieldId;
  private String captionFieldId;
  private String xpathAbsolute;
  private String xpathRelative;

  /**
   * Not part of the JSON: the {@link FwdNode} whose id is {@link #parentId}, wired by {@link
   * eu.europa.ted.eforms.sdk.analysis.SdkLoader#getFwdNodes()} the same way {@code
   * XmlStructureNode.parent} is wired for {@code fields/fields.json} (TEDEFO-5441). {@code null}
   * until wired, or if {@link #parentId} does not resolve to an existing node.
   */
  private FwdNode parent;

  public String getId() {
    return this.id;
  }

  public void setId(final String id) {
    this.id = id;
  }

  public String getParentId() {
    return this.parentId;
  }

  public void setParentId(final String parentId) {
    this.parentId = parentId;
  }

  public FwdNode getParent() {
    return this.parent;
  }

  public void setParent(final FwdNode parent) {
    this.parent = parent;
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

  public boolean isRepeatable() {
    return this.repeatable;
  }

  public void setRepeatable(final boolean repeatable) {
    this.repeatable = repeatable;
  }

  public String getBusinessEntityId() {
    return this.businessEntityId;
  }

  public void setBusinessEntityId(final String businessEntityId) {
    this.businessEntityId = businessEntityId;
  }

  public String getIdentifierFieldId() {
    return this.identifierFieldId;
  }

  public void setIdentifierFieldId(final String identifierFieldId) {
    this.identifierFieldId = identifierFieldId;
  }

  public String getCaptionFieldId() {
    return this.captionFieldId;
  }

  public void setCaptionFieldId(final String captionFieldId) {
    this.captionFieldId = captionFieldId;
  }
}
