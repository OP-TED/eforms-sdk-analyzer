package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Top-level content of {@code fields/fwd/nodes.json} (TEDEFO-5457): the array of nodes. */
public class FwdNodes implements Serializable {
  private static final long serialVersionUID = 1L;

  private final List<FwdNode> nodes = new ArrayList<>();

  public List<FwdNode> getNodes() {
    return this.nodes;
  }
}
