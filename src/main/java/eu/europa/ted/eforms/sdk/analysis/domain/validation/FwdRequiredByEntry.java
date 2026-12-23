package eu.europa.ted.eforms.sdk.analysis.domain.validation;

import java.io.Serializable;
import java.util.List;

/**
 * The fields and nodes that require a given field or node for one rule category, in the {@code
 * requiredBy} map of {@code validation/dependencies.json} (TEDEFO-5457). Unlike {@link
 * FwdDependencyRule}, there is no {@code ruleId} here: {@code requiredBy} is the reverse index of
 * {@code dependsOn}, grouped by category rather than by individual rule.
 */
public class FwdRequiredByEntry implements Serializable {
  private static final long serialVersionUID = 1L;

  private List<String> fields;
  private List<String> nodes;

  public List<String> getFields() {
    return this.fields;
  }

  public void setFields(final List<String> fields) {
    this.fields = fields;
  }

  public List<String> getNodes() {
    return this.nodes;
  }

  public void setNodes(final List<String> nodes) {
    this.nodes = nodes;
  }
}
