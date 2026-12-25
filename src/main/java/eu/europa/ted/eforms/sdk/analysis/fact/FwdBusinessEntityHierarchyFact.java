package eu.europa.ted.eforms.sdk.analysis.fact;

import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityHierarchyItem;

/** Fact over an entry of {@code fields/fwd/business-entity-hierarchy.json} (TEDEFO-5457). */
public class FwdBusinessEntityHierarchyFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  private final FwdBusinessEntityHierarchyItem entity;

  public FwdBusinessEntityHierarchyFact(final FwdBusinessEntityHierarchyItem entity) {
    this.entity = entity;
  }

  public String getParentId() {
    return this.entity.getParentId();
  }

  public String getNodeId() {
    return this.entity.getNodeId();
  }

  public String getLabelId() {
    return this.entity.getLabelId();
  }

  /** Mirrors {@code BusinessEntityFact.getIdentifierFieldId}. */
  public String getIdentifierFieldId() {
    return this.entity.getInstanceIdentifier() == null ? null
        : this.entity.getInstanceIdentifier().getIdentifierFieldId();
  }

  /** Mirrors {@code BusinessEntityFact.getCaptionFieldId}. */
  public String getCaptionFieldId() {
    return this.entity.getInstanceIdentifier() == null ? null
        : this.entity.getInstanceIdentifier().getCaptionFieldId();
  }

  /** Mirrors {@code BusinessEntityFact.getReferencedBusinessEntityId}. */
  public String getReferencedBusinessEntityId() {
    return this.entity.getInstanceIdentifier() == null ? null
        : this.entity.getInstanceIdentifier().getReferencedBusinessEntityId();
  }

  @Override
  public String getId() {
    return this.entity.getId();
  }

  @Override
  public String getTypeName() {
    return "fwdBusinessEntity";
  }
}
