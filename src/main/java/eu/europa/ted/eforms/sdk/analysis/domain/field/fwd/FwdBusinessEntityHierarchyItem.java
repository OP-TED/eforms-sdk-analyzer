package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import eu.europa.ted.eforms.sdk.analysis.domain.field.BusinessEntityChangeIdentification;
import eu.europa.ted.eforms.sdk.analysis.domain.field.BusinessEntityIdentifier;

/**
 * An entry of {@code fields/fwd/business-entity-hierarchy.json} (TEDEFO-5457): the SDK 2
 * forward-compatible business entity format. Kept separate from {@link
 * eu.europa.ted.eforms.sdk.analysis.domain.field.BusinessEntity} (the {@code businessEntities}
 * array of {@code fields/fields.json}) for the same reason as {@link FwdField} vs. {@code Field}
 * — the two shapes are produced independently — even though this one is close enough to reuse
 * {@link BusinessEntityChangeIdentification} and {@link BusinessEntityIdentifier} as-is for its
 * {@code changeIdentification} and {@code instanceIdentifier} properties.
 *
 * <p>The one substantive rename: {@code nodeId} here is {@code repeatsWithNodeId} in {@code
 * fields/fields.json}.
 */
public class FwdBusinessEntityHierarchyItem implements Serializable {
  private static final long serialVersionUID = 1L;

  private String id;
  private String name;
  private String description;
  private String labelId;
  private boolean repeatable;
  private String parentId;
  private String nodeId;

  private BusinessEntityChangeIdentification changeIdentification;
  private BusinessEntityIdentifier instanceIdentifier;

  public String getId() {
    return this.id;
  }

  public void setId(final String id) {
    this.id = id;
  }

  public String getName() {
    return this.name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getDescription() {
    return this.description;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  public String getLabelId() {
    return this.labelId;
  }

  public void setLabelId(final String labelId) {
    this.labelId = labelId;
  }

  public boolean isRepeatable() {
    return this.repeatable;
  }

  public void setRepeatable(final boolean repeatable) {
    this.repeatable = repeatable;
  }

  public String getParentId() {
    return this.parentId;
  }

  public void setParentId(final String parentId) {
    this.parentId = parentId;
  }

  public String getNodeId() {
    return this.nodeId;
  }

  public void setNodeId(final String nodeId) {
    this.nodeId = nodeId;
  }

  public BusinessEntityChangeIdentification getChangeIdentification() {
    return this.changeIdentification;
  }

  public void setChangeIdentification(
      final BusinessEntityChangeIdentification changeIdentification) {
    this.changeIdentification = changeIdentification;
  }

  public BusinessEntityIdentifier getInstanceIdentifier() {
    return this.instanceIdentifier;
  }

  public void setInstanceIdentifier(final BusinessEntityIdentifier instanceIdentifier) {
    this.instanceIdentifier = instanceIdentifier;
  }
}
