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
import eu.europa.ted.eforms.sdk.analysis.vo.ValidationResult;

/**
 * The check for fields that can be withheld walks what a view template includes, as the toolkit
 * translates it, and gives the position of a warning in the file where it is written.
 */
class EfxValidatorIncludeTest {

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

  /**
   * Validates view template 3, which includes the file lines.efx, in a copy of the efx-2 test SDK.
   *
   * @return the warnings, after checking that there is no error
   */
  private List<ValidationResult> warningsOf(final Path sdk, final String included,
      final String template) throws Exception {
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

    final EfxValidator validator = new EfxValidator(sdk);
    validator.validateTemplates();
    assertEquals(Set.of(), validator.getErrors());
    return List.copyOf(validator.getWarnings());
  }
}
