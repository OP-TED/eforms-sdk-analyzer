package eu.europa.ted.eforms.sdk.analysis.domain.validation;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Top-level content of {@code validation/dependencies.json} (TEDEFO-5457): for each field and
 * each node, what it depends on and what requires it.
 */
public class FwdDependencies implements Serializable {
  private static final long serialVersionUID = 1L;

  private final List<FwdDependencyEntry> fields = new ArrayList<>();
  private final List<FwdDependencyEntry> nodes = new ArrayList<>();

  public List<FwdDependencyEntry> getFields() {
    return this.fields;
  }

  public List<FwdDependencyEntry> getNodes() {
    return this.nodes;
  }
}
