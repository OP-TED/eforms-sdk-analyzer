package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Top-level content of {@code fields/fwd/business-entity-hierarchy.json} (TEDEFO-5457): the
 * array of business entities, under the {@code hierarchy} key.
 */
public class FwdBusinessEntityHierarchy implements Serializable {
  private static final long serialVersionUID = 1L;

  private final List<FwdBusinessEntityHierarchyItem> hierarchy = new ArrayList<>();

  public List<FwdBusinessEntityHierarchyItem> getHierarchy() {
    return this.hierarchy;
  }
}
