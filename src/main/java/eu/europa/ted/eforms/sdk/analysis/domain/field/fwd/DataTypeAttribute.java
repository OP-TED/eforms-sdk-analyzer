package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;

/**
 * The attribute a {@link FwdDataType} carries (e.g. the {@code currencyID} of {@code amount}, or
 * the {@code listName} of {@code code}), from {@code fields/fwd/data-types.json} (TEDEFO-5457).
 */
public class DataTypeAttribute implements Serializable {
  private static final long serialVersionUID = 1L;

  private String name;
  private String description;
  private String type;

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

  public String getType() {
    return this.type;
  }

  public void setType(final String type) {
    this.type = type;
  }
}
