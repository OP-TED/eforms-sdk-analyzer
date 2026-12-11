package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;

/**
 * TEDEFO-5457: {@code disclosureControl} property of a field in {@code fields/fwd/fields.json}
 * (SDK 2). It replaces the {@code privacy} property of {@code fields/fields.json} (SDK 1), but
 * carries only the withholding group id; the other privacy-related ids (justification code,
 * justification description, publication date) are no longer per-field in SDK 2.
 */
public class DisclosureControl implements Serializable {
  private static final long serialVersionUID = 1L;

  private String groupId;

  public String getGroupId() {
    return this.groupId;
  }

  public void setGroupId(final String groupId) {
    this.groupId = groupId;
  }
}
