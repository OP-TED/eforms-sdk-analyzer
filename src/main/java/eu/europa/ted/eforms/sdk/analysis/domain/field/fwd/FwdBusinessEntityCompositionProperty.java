package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * One node of the recursive composition tree in {@code
 * fields/fwd/business-entity-composition.json} (TEDEFO-5457). A property is either:
 * <ul>
 * <li>{@code type == "entity"}: a nested business entity (its {@code entityType}, optionally its
 * {@code nodeId} and {@code absoluteXpath}), with its own {@code properties} underneath, or
 * <li>{@code type == "primitive"}: a leaf value (its {@code primitiveType}, and usually a {@code
 * fieldId} and {@code absoluteXpath}; a handful of privacy-related leaves carry neither).
 * </ul>
 */
public class FwdBusinessEntityCompositionProperty implements Serializable {
  private static final long serialVersionUID = 1L;

  private String name;
  private String type;
  private String entityType;
  private String nodeId;
  private String fieldId;
  private String absoluteXpath;
  private String primitiveType;

  private final List<FwdBusinessEntityCompositionProperty> properties = new ArrayList<>();

  public String getName() {
    return this.name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getType() {
    return this.type;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public String getEntityType() {
    return this.entityType;
  }

  public void setEntityType(final String entityType) {
    this.entityType = entityType;
  }

  public String getNodeId() {
    return this.nodeId;
  }

  public void setNodeId(final String nodeId) {
    this.nodeId = nodeId;
  }

  public String getFieldId() {
    return this.fieldId;
  }

  public void setFieldId(final String fieldId) {
    this.fieldId = fieldId;
  }

  public String getAbsoluteXpath() {
    return this.absoluteXpath;
  }

  public void setAbsoluteXpath(final String absoluteXpath) {
    this.absoluteXpath = absoluteXpath;
  }

  public String getPrimitiveType() {
    return this.primitiveType;
  }

  public void setPrimitiveType(final String primitiveType) {
    this.primitiveType = primitiveType;
  }

  public List<FwdBusinessEntityCompositionProperty> getProperties() {
    return this.properties;
  }

  /** This property and every descendant underneath it, depth-first, including itself first. */
  public List<FwdBusinessEntityCompositionProperty> flatten() {
    final List<FwdBusinessEntityCompositionProperty> result = new ArrayList<>();
    collect(this, result);
    return result;
  }

  private static void collect(final FwdBusinessEntityCompositionProperty property,
      final List<FwdBusinessEntityCompositionProperty> into) {
    into.add(property);
    for (final FwdBusinessEntityCompositionProperty child : property.getProperties()) {
      collect(child, into);
    }
  }
}
