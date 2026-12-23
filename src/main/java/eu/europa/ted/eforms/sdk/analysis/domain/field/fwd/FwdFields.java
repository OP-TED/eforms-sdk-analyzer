package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Top-level content of {@code fields/fwd/fields.json} (TEDEFO-5457): just the array of fields,
 * unlike {@code fields/fields.json} which also carries the nodes and business entities.
 */
public class FwdFields implements Serializable {
  private static final long serialVersionUID = 1L;

  private final List<FwdField> fields = new ArrayList<>();

  public List<FwdField> getFields() {
    return this.fields;
  }
}
