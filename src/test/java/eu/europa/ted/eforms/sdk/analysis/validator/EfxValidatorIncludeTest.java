package eu.europa.ted.eforms.sdk.analysis.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import eu.europa.ted.eforms.sdk.analysis.vo.SdkSection;
import eu.europa.ted.eforms.sdk.analysis.vo.ValidationResult;

/**
 * The check for fields that can be withheld walks what a view template includes, as the toolkit
 * translates it, and gives the position of a warning in the file where it is written.
 */
class EfxValidatorIncludeTest {

  @Test
  void warnsAtTheEntityReferenceInTheIncludedFile(@TempDir final Path sdk) throws Exception {
    final String line = "WITH notice DISPLAY ${concat(.formType, '')};";
    final List<ValidationResult> warnings = this.warningsOf(sdk, line + "\n",
        "// View 3\n#include \"lines.efx\"\n");

    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).getMessage().startsWith(
        "line 1:" + line.indexOf(".formType") + " in 'lines.efx' Field 'BT-03-notice'"),
        warnings.get(0).getMessage());
  }

  @Test
  void warnsAboutAnIncludedLine(@TempDir final Path sdk) throws Exception {
    final List<ValidationResult> warnings = warningsOf(sdk,
        "WITH ND-Root DISPLAY ${concat(BT-03-notice, '')};\n",
        "// View 3\n#include \"lines.efx\"\n");

    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).getMessage().startsWith("line 1:30 in 'lines.efx' "),
        warnings.get(0).getMessage());
  }

  @Test
  void warnsAboutALineAfterAnInclude(@TempDir final Path sdk) throws Exception {
    final List<ValidationResult> warnings = warningsOf(sdk,
        "WITH ND-Root DISPLAY a;\nWITH ND-Root DISPLAY b;\n",
        "// View 3\n#include \"lines.efx\"\nWITH ND-Root DISPLAY ${concat(BT-03-notice, '')};\n");

    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).getMessage().startsWith("line 3:30 Field"),
        warnings.get(0).getMessage());
  }

  @Test
  void reportsAnUndefinedCodelistAsAnSdkDataError(@TempDir final Path sdk)
      throws Exception {
    // The test SDK has BT-01-notice, but omits the eforms-legal-basis codelist it refers to.
    final EfxValidator validator = this.validate(sdk, "WITH ND-Root DISPLAY #{{BT-01-notice}};\n",
        "// View 3\n#include \"lines.efx\"\n");
    assertEquals(1, validator.getErrors().size());
    assertEquals("SDK data error: unknown codelist", validator.getFindings().get(0).getProblem());
    final String detail = validator.getFindings().get(0).getResult().getMessage();
    assertTrue(detail.contains("BT-01-notice"), detail);
    assertTrue(detail.contains("eforms-legal-basis"), detail);
  }

  @Test
  void aBrokenCompositionIsReportedOnceAndFieldNotationStillWorks(@TempDir final Path sdk)
      throws Exception {
    this.prepareSdk(sdk, "WITH ND-Root DISPLAY ${concat(BT-03-notice, '')};\n",
        "// View 3\n#include \"lines.efx\"\n");
    final Path file = sdk.resolve("fields/fwd/business-entity-composition.json");
    Files.writeString(file, Files.readString(file).replace("BT-03-notice", "BT-999-Unknown"));

    final EfxValidator validator = new EfxValidator(sdk).validateTemplates();
    assertEquals(1, validator.getWarnings().size());
    assertEquals(1, validator.getErrors().size());
    final ValidationResult error = validator.getErrors().iterator().next();
    assertTrue(error.getMessage().contains("BT-999-Unknown"), error.getMessage());
    assertEquals(SdkSection.FIELDS_AND_NODES, SdkSection.forType(error.getSubject().getType()));
    validator.validateExpressions();
    assertEquals(1L, validator.getFindings().stream()
        .filter(f -> f.getProblem().equals("SDK data error: invalid business entity metadata")).count());
  }

  @Test
  void anSdkWithoutBusinessEntityFilesStillSupportsFieldNotation(@TempDir final Path sdk)
      throws Exception {
    this.prepareSdk(sdk, "WITH ND-Root DISPLAY ${concat(BT-03-notice, '')};\n",
        "// View 3\n#include \"lines.efx\"\n");
    for (String file : List.of("hierarchy", "properties", "composition")) {
      Files.delete(sdk.resolve("fields/fwd/business-entity-" + file + ".json"));
    }
    final EfxValidator validator = new EfxValidator(sdk).validateTemplates();
    assertEquals(Set.of(), validator.getErrors());
    assertEquals(1, validator.getWarnings().size());
  }

  private List<ValidationResult> warningsOf(final Path sdk, final String included,
      final String template) throws Exception {
    final EfxValidator validator = this.validate(sdk, included, template);
    assertEquals(Set.of(), validator.getErrors());
    return List.copyOf(validator.getWarnings());
  }

  private EfxValidator validate(final Path sdk, final String included,
      final String template) throws Exception {
    this.prepareSdk(sdk, included, template);
    return new EfxValidator(sdk).validateTemplates();
  }

  private void prepareSdk(final Path sdk, final String included, final String template) throws Exception {
    final Path tests = Path.of(getClass().getResource("/eforms-sdk-tests/efx-2").toURI());
    try (Stream<Path> files = Files.walk(tests)) {
      for (final Path file : files.toList()) {
        Files.copy(file, sdk.resolve(tests.relativize(file).toString()),
            StandardCopyOption.REPLACE_EXISTING);
      }
    }
    final Path viewTemplates = sdk.resolve("view-templates");
    Files.writeString(viewTemplates.resolve("view-templates.json"), "{\n"
        + "  \"ublVersion\" : \"2.3\",\n"
        + "  \"sdkVersion\" : \"2.0.0\",\n"
        + "  \"metadataDatabase\" : {\n"
        + "    \"version\" : \"2.0.0\",\n"
        + "    \"createdOn\" : \"2023-02-17T12:00:00\"\n"
        + "  },\n"
        + "  \"viewTemplates\" : [ {\n"
        + "    \"id\" : \"3\",\n"
        + "    \"filename\" : \"3.efx\",\n"
        + "    \"description\" : \"Includes lines that use a field that can be withheld\",\n"
        + "    \"_noticeSubtypeIds\" : [ \"1\" ],\n"
        + "    \"_label\" : \"view|name|3\"\n"
        + "  } ]\n"
        + "}\n");
    Files.writeString(viewTemplates.resolve("lines.efx"), included);
    Files.writeString(viewTemplates.resolve("3.efx"), template);
  }
}
