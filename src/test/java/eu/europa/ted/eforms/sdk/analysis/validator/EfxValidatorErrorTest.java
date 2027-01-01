package eu.europa.ted.eforms.sdk.analysis.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import eu.europa.ted.efx.exceptions.SdkInconsistencyException;
import eu.europa.ted.efx.exceptions.SymbolResolutionException;

class EfxValidatorErrorTest {

  @Test
  void groupsSdkErrorsByCodeAcrossDifferentFields() {
    for (String id : new String[] {"BT-1", "BT-2"}) {
      assertEquals("SDK data error: missing privacy code field",
          EfxValidator.efxProblem(SdkInconsistencyException.missingPrivacyCodeField(id)));
    }
    assertEquals("SDK data error: unknown data type",
        EfxValidator.efxProblem(SdkInconsistencyException.unknownDataType("missing")));
  }

  @Test
  void retainsTheDistinctionBetweenAnEfxErrorAndAnAnalyzerFailure() {
    assertEquals("EFX compilation error: unknown codelist",
        EfxValidator.efxProblem(SymbolResolutionException.unknownCodelist("missing")));
    assertEquals("Unexpected analyzer error: IllegalStateException",
        EfxValidator.efxProblem(new IllegalStateException()));
  }
}
