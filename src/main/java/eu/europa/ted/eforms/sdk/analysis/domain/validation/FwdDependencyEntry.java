package eu.europa.ted.eforms.sdk.analysis.domain.validation;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * One entry of {@code validation/dependencies.json} (TEDEFO-5457): for one field or one node
 * (identified by {@code id}), the rules it depends on and the fields/nodes that require it, each
 * grouped by rule category (e.g. {@code assert}; more categories such as {@code mandatory} or
 * {@code forbidden} are expected to appear as the file grows, hence the open {@code Map} shape
 * below rather than one fixed field per category).
 */
public class FwdDependencyEntry implements Serializable {
  private static final long serialVersionUID = 1L;

  private String id;
  private Map<String, List<FwdDependencyRule>> dependsOn;
  private Map<String, FwdRequiredByEntry> requiredBy;

  /**
   * Not part of the JSON: whether this entry came from the {@code fields} or the {@code nodes}
   * array of {@code validation/dependencies.json}. Set by the loader after deserialization, since
   * {@code dependencies.json} does not say so itself — only which top-level array the entry is in.
   */
  @JsonIgnore
  private String entryKind;

  public String getId() {
    return this.id;
  }

  public void setId(final String id) {
    this.id = id;
  }

  public Map<String, List<FwdDependencyRule>> getDependsOn() {
    return this.dependsOn;
  }

  public void setDependsOn(final Map<String, List<FwdDependencyRule>> dependsOn) {
    this.dependsOn = dependsOn;
  }

  public Map<String, FwdRequiredByEntry> getRequiredBy() {
    return this.requiredBy;
  }

  public void setRequiredBy(final Map<String, FwdRequiredByEntry> requiredBy) {
    this.requiredBy = requiredBy;
  }

  public String getEntryKind() {
    return this.entryKind;
  }

  public void setEntryKind(final String entryKind) {
    this.entryKind = entryKind;
  }
}
