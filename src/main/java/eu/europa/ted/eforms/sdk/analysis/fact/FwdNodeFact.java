package eu.europa.ted.eforms.sdk.analysis.fact;

import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdNode;

/** Fact over a node of {@code fields/fwd/nodes.json} (TEDEFO-5457). */
public class FwdNodeFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  private final FwdNode node;

  public FwdNodeFact(final FwdNode node) {
    this.node = node;
  }

  public String getParentId() {
    return this.node.getParentId();
  }

  public String getBusinessEntityId() {
    return this.node.getBusinessEntityId();
  }

  @Override
  public String getId() {
    return this.node.getId();
  }

  @Override
  public String getTypeName() {
    return "fwdNode";
  }
}
