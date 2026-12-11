package eu.europa.ted.eforms.sdk.analysis.fact;

import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdDataType;

/**
 * Fact over a data type of {@code fields/fwd/data-types.json} (TEDEFO-5457). Identified by its
 * {@code type} (e.g. {@code amount}, {@code code}) rather than an {@code id} property, since the
 * JSON has no separate id field.
 */
public class FwdDataTypeFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  private final FwdDataType dataType;

  public FwdDataTypeFact(final FwdDataType dataType) {
    this.dataType = dataType;
  }

  @Override
  public String getId() {
    return this.dataType.getType();
  }

  @Override
  public String getTypeName() {
    return "fwdDataType";
  }
}
