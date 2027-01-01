package eu.europa.ted.eforms.sdk.analysis.fact;

/** The SDK 2 hierarchy, property declarations and composition are loaded together. */
public final class BusinessEntityMetadataFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  @Override
  public String getId() {
    return "fields/fwd";
  }

  @Override
  public String getTypeName() {
    return "businessEntityMetadata";
  }
}
