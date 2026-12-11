package eu.europa.ted.eforms.sdk.analysis.fact;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import eu.europa.ted.eforms.sdk.analysis.domain.validation.FwdDependencyEntry;
import eu.europa.ted.eforms.sdk.analysis.domain.validation.FwdDependencyRule;
import eu.europa.ted.eforms.sdk.analysis.domain.validation.FwdRequiredByEntry;

/**
 * Fact over one entry of {@code validation/dependencies.json} (TEDEFO-5457): everything a single
 * field or node depends on and is required by, across every rule category present in the file.
 */
public class FwdDependencyFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  private final FwdDependencyEntry entry;

  public FwdDependencyFact(final FwdDependencyEntry entry) {
    this.entry = entry;
  }

  /** {@code "field"} or {@code "node"}, depending on which array of the file this entry came from. */
  public String getEntryKind() {
    return this.entry.getEntryKind();
  }

  /** Every field id referenced anywhere in this entry's {@code dependsOn} or {@code requiredBy}. */
  public Set<String> getAllReferencedFieldIds() {
    final Set<String> fieldIds = new HashSet<>();
    forEachDependsOnRule(rule -> addAllIfPresent(fieldIds, rule.getFields()));
    forEachRequiredByEntry(entry -> addAllIfPresent(fieldIds, entry.getFields()));
    return fieldIds;
  }

  /** Every node id referenced anywhere in this entry's {@code dependsOn} or {@code requiredBy}. */
  public Set<String> getAllReferencedNodeIds() {
    final Set<String> nodeIds = new HashSet<>();
    forEachDependsOnRule(rule -> addAllIfPresent(nodeIds, rule.getNodes()));
    forEachRequiredByEntry(entry -> addAllIfPresent(nodeIds, entry.getNodes()));
    return nodeIds;
  }

  /** Every codelist id referenced anywhere in this entry's {@code dependsOn}. */
  public Set<String> getAllReferencedCodelistIds() {
    final Set<String> codelistIds = new HashSet<>();
    forEachDependsOnRule(rule -> addAllIfPresent(codelistIds, rule.getCodelists()));
    return codelistIds;
  }

  private void forEachDependsOnRule(final java.util.function.Consumer<FwdDependencyRule> action) {
    if (this.entry.getDependsOn() == null) {
      return;
    }
    for (final List<FwdDependencyRule> rules : this.entry.getDependsOn().values()) {
      if (rules != null) {
        rules.forEach(action);
      }
    }
  }

  private void forEachRequiredByEntry(
      final java.util.function.Consumer<FwdRequiredByEntry> action) {
    if (this.entry.getRequiredBy() == null) {
      return;
    }
    this.entry.getRequiredBy().values().forEach(action);
  }

  private static void addAllIfPresent(final Set<String> target, final List<String> source) {
    if (source != null) {
      target.addAll(source);
    }
  }

  @Override
  public String getId() {
    return this.entry.getId();
  }

  @Override
  public String getTypeName() {
    return "fwdDependency";
  }
}
