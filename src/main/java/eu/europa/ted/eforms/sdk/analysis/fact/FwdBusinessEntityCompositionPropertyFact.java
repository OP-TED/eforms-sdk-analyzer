package eu.europa.ted.eforms.sdk.analysis.fact;

import org.apache.commons.lang3.StringUtils;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdBusinessEntityCompositionProperty;

/**
 * Fact over one (flattened) node of the {@code fields/fwd/business-entity-composition.json}
 * tree (TEDEFO-5457). The loader flattens the recursive tree into one fact per node (see {@code
 * FwdBusinessEntityCompositionProperty.flatten()}) so it can be loaded into a {@code DataStore}
 * like every other fact type, instead of requiring rules to walk the tree themselves.
 *
 * <p>There is no single id-bearing property in the JSON (a {@code name} like {@code country}
 * can legitimately repeat at different places in the tree), so {@link #getId()} picks the first
 * of {@code absoluteXpath}, {@code fieldId}, {@code nodeId} or {@code name} that is set, purely
 * for human-readable reporting.
 */
public class FwdBusinessEntityCompositionPropertyFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  private final FwdBusinessEntityCompositionProperty property;

  public FwdBusinessEntityCompositionPropertyFact(
      final FwdBusinessEntityCompositionProperty property) {
    this.property = property;
  }

  public String getType() {
    return this.property.getType();
  }

  public String getEntityType() {
    return this.property.getEntityType();
  }

  public String getNodeId() {
    return this.property.getNodeId();
  }

  public String getFieldId() {
    return this.property.getFieldId();
  }

  @Override
  public String getId() {
    return StringUtils.firstNonBlank(this.property.getAbsoluteXpath(), this.property.getFieldId(),
        this.property.getNodeId(), this.property.getName());
  }

  @Override
  public String getTypeName() {
    return "fwdBusinessEntityCompositionProperty";
  }
}
