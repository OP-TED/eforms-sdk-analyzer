package eu.europa.ted.eforms.sdk.analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.DisclosureControl;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdField;

/**
 * TEDEFO-5505: a field of {@code fields/fwd/fields.json} can publish two EFX expressions next to
 * the withholding group in its {@code disclosureControl}.
 */
class SdkLoaderFwdFieldsTest {
  private static final Path SDK_FOLDER =
      Path.of("src", "test", "resources", "eforms-sdk-tests", "tedefo-5505");

  private List<FwdField> fields;

  @BeforeEach
  void loadFields() throws Exception {
    this.fields = new SdkLoader(SDK_FOLDER).getFwdFields().getFields();
  }

  @Test
  void disclosureControlKeepsItsExpressions() {
    final DisclosureControl control = getDisclosureControl("BT-16-Organization-Company");

    assertEquals("eop-info", control.getGroupId());
    assertEquals("WITH BT-16-Organization-Company COMPUTE "
        + "(OPT-200-Organization-Company in OPT-300-Tenderer"
        + " or OPT-200-Organization-Company in OPT-301-Tenderer-SubCont)",
        control.getWithholdingCondition());
    assertEquals("WITH ND-Root SELECT /BT-16-Organization-Company"
        + "[(OPT-200-Organization-Company in OPT-300-Tenderer"
        + " or OPT-200-Organization-Company in OPT-301-Tenderer-SubCont)]",
        control.getUndisclosedFieldSelector());
  }

  @Test
  void disclosureControlExpressionsAreOptional() {
    final DisclosureControl control = getDisclosureControl("BT-1-Lot");

    assertEquals("group-only", control.getGroupId());
    assertNull(control.getWithholdingCondition());
    assertNull(control.getUndisclosedFieldSelector());
  }

  @Test
  void disclosureControlIsOptional() {
    assertNull(getDisclosureControl("BT-2-Lot"));
  }

  private DisclosureControl getDisclosureControl(final String fieldId) {
    return this.fields.stream()
        .filter(field -> fieldId.equals(field.getId()))
        .findFirst()
        .orElseThrow()
        .getDisclosureControl();
  }
}
