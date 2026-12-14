package eu.europa.ted.eforms.sdk.analysis.fact;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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

  public FwdNode getParent() {
    return this.node.getParent();
  }

  public String getXpathAbsolute() {
    return this.node.getXpathAbsolute();
  }

  public String getXpathRelative() {
    return this.node.getXpathRelative();
  }

  public String getBusinessEntityId() {
    return this.node.getBusinessEntityId();
  }

  /**
   * Returns the list of ancestors, starting from the node: the node parent, then grand-parent,
   * etc. Mirrors {@code NodeFact.getAncestors}: if the structure is incorrect and a node is its
   * own ancestor, this puts the node in the list and returns it, to avoid an infinite loop.
   */
  public List<FwdNode> getAncestors() {
    final List<FwdNode> result = new ArrayList<>();
    final Set<FwdNode> visited = new HashSet<>();
    FwdNode current = this.node.getParent();

    while (current != null && visited.add(current)) {
      result.add(current);
      current = current.getParent();
    }

    return result;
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
