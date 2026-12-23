package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;

/**
 * An entry of {@code fields/fwd/business-entity-properties.json} (TEDEFO-5457): one property of
 * a business entity (identified by {@code entityId}, an id of {@link
 * FwdBusinessEntityHierarchyItem}), e.g. {@code Address.addressLine1}.
 */
public class FwdBusinessEntityProperty implements Serializable {
  private static final long serialVersionUID = 1L;

  private String name;
  private String entityId;
  private String businessTermId;
  private String dataType;
  private boolean repeatable;

  /** Set when this property is an entity reference reusing another entity's shape, e.g. {@code UBO}. */
  private String entityType;

  /** Id of another entity this property inherits its shape from, when {@code entityType} is set. */
  private String inherits;

  public String getName() {
    return this.name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getEntityId() {
    return this.entityId;
  }

  public void setEntityId(final String entityId) {
    this.entityId = entityId;
  }

  public String getBusinessTermId() {
    return this.businessTermId;
  }

  public void setBusinessTermId(final String businessTermId) {
    this.businessTermId = businessTermId;
  }

  public String getDataType() {
    return this.dataType;
  }

  public void setDataType(final String dataType) {
    this.dataType = dataType;
  }

  public boolean isRepeatable() {
    return this.repeatable;
  }

  public void setRepeatable(final boolean repeatable) {
    this.repeatable = repeatable;
  }

  public String getEntityType() {
    return this.entityType;
  }

  public void setEntityType(final String entityType) {
    this.entityType = entityType;
  }

  public String getInherits() {
    return this.inherits;
  }

  public void setInherits(final String inherits) {
    this.inherits = inherits;
  }
}
