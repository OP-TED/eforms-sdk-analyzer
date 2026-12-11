package eu.europa.ted.eforms.sdk.analysis.fact;

import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityProperty;

/**
 * Fact over an entry of {@code fields/fwd/business-entity-properties.json} (TEDEFO-5457). The
 * JSON has no id of its own for a property, so {@link #getId()} synthesizes one as {@code
 * entityId + "." + name} (e.g. {@code Address.addressLine1}), unique within the file.
 */
public class FwdBusinessEntityPropertyFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  private final FwdBusinessEntityProperty property;

  public FwdBusinessEntityPropertyFact(final FwdBusinessEntityProperty property) {
    this.property = property;
  }

  public String getName() {
    return this.property.getName();
  }

  public String getEntityId() {
    return this.property.getEntityId();
  }

  @Override
  public String getId() {
    return this.property.getEntityId() + "." + this.property.getName();
  }

  @Override
  public String getTypeName() {
    return "fwdBusinessEntityProperty";
  }
}
