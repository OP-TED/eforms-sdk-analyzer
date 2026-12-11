package eu.europa.ted.eforms.sdk.analysis.domain.validation;

import java.io.Serializable;
import java.util.List;

/**
 * One entry of a {@code dependsOn} category in {@code validation/dependencies.json}
 * (TEDEFO-5457): a single rule, identified by {@code ruleId}, and the fields, nodes and
 * codelists it reads.
 */
public class FwdDependencyRule implements Serializable {
  private static final long serialVersionUID = 1L;

  private String ruleId;
  private List<String> fields;
  private List<String> nodes;
  private List<String> codelists;

  public String getRuleId() {
    return this.ruleId;
  }

  public void setRuleId(final String ruleId) {
    this.ruleId = ruleId;
  }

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

  public List<String> getCodelists() {
    return this.codelists;
  }

  public void setCodelists(final List<String> codelists) {
    this.codelists = codelists;
  }
}
