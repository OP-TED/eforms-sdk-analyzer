package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Top-level content of {@code fields/fwd/business-entity-composition.json} (TEDEFO-5457): how
 * the {@code id} entity (always {@code Notice}, the root) is composed of nested entities and
 * primitive leaves. Unlike the other fwd files this one is a single tree, not an array of
 * independent items — {@link #flatten()} exposes it as one, so it can be loaded into a {@code
 * DataStore} the same way as every other fact (one row per flattened tree node).
 */
public class FwdBusinessEntityComposition implements Serializable {
  private static final long serialVersionUID = 1L;

  private String id;

  private final List<FwdBusinessEntityCompositionProperty> properties = new ArrayList<>();

  public String getId() {
    return this.id;
  }

  public void setId(final String id) {
    this.id = id;
  }

  public List<FwdBusinessEntityCompositionProperty> getProperties() {
    return this.properties;
  }

  /** Every property in the tree, depth-first, flattened into a single list. */
  public List<FwdBusinessEntityCompositionProperty> flatten() {
    return this.properties.stream()
        .flatMap(p -> p.flatten().stream())
        .collect(Collectors.toList());
  }
}
