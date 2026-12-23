package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Top-level content of {@code fields/fwd/business-entity-properties.json} (TEDEFO-5457): the
 * array of business entity properties.
 */
public class FwdBusinessEntityProperties implements Serializable {
  private static final long serialVersionUID = 1L;

  private final List<FwdBusinessEntityProperty> properties = new ArrayList<>();

  public List<FwdBusinessEntityProperty> getProperties() {
    return this.properties;
  }
}
