package eu.europa.ted.eforms.sdk.analysis.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import eu.europa.ted.eforms.sdk.analysis.vo.Finding;

/**
 * The listener that warns about fields that can be withheld follows a variable by its name: the
 * last declaration of a name before it is used is the one the use refers to. That holds because a
 * view template cannot declare a variable again while a variable of the same name is in scope. A
 * view template that does, with a variable or the variable of an iteration, is reported as an EFX
 * compilation error, and the listener never walks it.
 */
class EfxValidatorVariableScopeTest {

  @ParameterizedTest
  @ValueSource(strings = {
      "1 WITH ND-Root, text:$x = BT-02-notice DISPLAY a;\n"
          + "\t2 WITH ND-Root, text:$x = BT-01-notice DISPLAY b: ${$x};\n",
      "1 WITH ND-Root, text:$x = BT-02-notice DISPLAY a;\n"
          + "\t2 WITH ND-Root DISPLAY ${string-join(for text:$x in BT-01-notice return $x, '')};"
          + "\n"})
  void reportsAVariableDeclaredAgainWhileInScope(final String lines, @TempDir final Path sdk)
      throws Exception {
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
        + "    \"description\" : \"Declares a variable again while it is in scope\",\n"
        + "    \"_noticeSubtypeIds\" : [ \"1\" ],\n"
        + "    \"_label\" : \"view|name|3\"\n"
        + "  } ]\n"
        + "}\n");
    Files.writeString(viewTemplates.resolve("3.efx"), "// View 3\n" + lines);

    final EfxValidator validator = new EfxValidator(sdk);
    validator.validateTemplates();
    final List<Finding> findings = validator.getFindings();

    assertEquals(1, findings.size());
    assertEquals("EFX compilation error: invalid identifier", findings.get(0).getProblem());
    assertTrue(findings.get(0).getResult().getMessage().contains("$x"));
  }
}
