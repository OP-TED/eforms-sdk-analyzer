package eu.europa.ted.eforms.sdk.analysis.fact;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import eu.europa.ted.eforms.sdk.analysis.domain.field.XmlElementPosition;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdNode;
import eu.europa.ted.eforms.sdk.analysis.util.XPathUtils;
import eu.europa.ted.eforms.xpath.XPathProcessor;

/** Fact over a node of {@code fields/fwd/nodes.json} (TEDEFO-5457). */
public class FwdNodeFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  private final FwdNode node;

  private int stepCount = 0;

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

  public List<XmlElementPosition> getXsdSequenceOrder() {
    return this.node.getXsdSequenceOrder();
  }

  public int getXsdSequenceOrderCount() {
    return getXsdSequenceOrder() == null ? 0 : getXsdSequenceOrder().size();
  }

  /** Mirrors {@code NodeFact.getXpathRelativeElementCount}. */
  public int getXpathRelativeElementCount() {
    if (this.stepCount == 0 && getXpathRelative() != null) {
      this.stepCount = XPathProcessor.parse(getXpathRelative()).getSteps().size();
    }
    return this.stepCount;
  }

  /**
   * Mirrors {@code NodeFact.getInvalidXpathRelativeSteps}, tolerating a null relative XPath
   * (returning no invalid steps) rather than throwing: a minimal test fixture for one fwd rule has
   * no reason to fill in every node's xpathRelative just so this unrelated rule over the same
   * fwdNodes data store doesn't crash the whole validation run instead of simply not matching
   * (TEDEFO-5441).
   */
  public List<String> getInvalidXpathRelativeSteps() {
    if (getXpathRelative() == null) {
      return List.of();
    }
    return XPathProcessor.parse(getXpathRelative()).getSteps().stream()
        .map(s -> s.getStepText())
        .filter(s -> XPathUtils.isAscendingStep(s))
        .collect(Collectors.toList());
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
