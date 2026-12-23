package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Top-level content of {@code fields/fwd/data-types.json} (TEDEFO-5457): the array of data types. */
public class FwdDataTypes implements Serializable {
  private static final long serialVersionUID = 1L;

  private final List<FwdDataType> dataTypes = new ArrayList<>();

  public List<FwdDataType> getDataTypes() {
    return this.dataTypes;
  }
}
