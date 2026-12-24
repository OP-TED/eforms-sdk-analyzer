package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;

/**
 * TEDEFO-5457: {@code disclosureControl} property of a field in {@code fields/fwd/fields.json}
 * (SDK 2). It replaces the {@code privacy} property of {@code fields/fields.json} (SDK 1). It
 * carries the withholding group id and, for some fields, two EFX expressions: the condition under
 * which the field can be withheld, and the selector of the occurrences that meet it (TEDEFO-5505).
 * The other privacy-related ids (justification code, justification description, publication date)
 * are no longer per-field in SDK 2.
 */
public class DisclosureControl implements Serializable {
  private static final long serialVersionUID = 1L;

  private String groupId;

  /** It can be null if the field has no condition of its own. */
  private String withholdingCondition;

  /** It can be null if the field has no selector of its own. */
  private String undisclosedFieldSelector;

  public String getGroupId() {
    return this.groupId;
  }

  public void setGroupId(final String groupId) {
    this.groupId = groupId;
  }

  public String getWithholdingCondition() {
    return this.withholdingCondition;
  }

  public void setWithholdingCondition(final String withholdingCondition) {
    this.withholdingCondition = withholdingCondition;
  }

  public String getUndisclosedFieldSelector() {
    return this.undisclosedFieldSelector;
  }

  public void setUndisclosedFieldSelector(final String undisclosedFieldSelector) {
    this.undisclosedFieldSelector = undisclosedFieldSelector;
  }
}
