package eu.europa.ted.eforms.sdk.analysis.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import eu.europa.ted.eforms.sdk.analysis.vo.ValidationResult;

/**
 * The listener that warns about fields that can be withheld follows a variable by its name: the
 * last declaration of a name before it is used is the one the use refers to. That holds because a
 * view template cannot declare a variable again while a variable of the same name is in scope. A
 * view template that does is an error of the analyser, and the listener never walks it.
 */
class EfxValidatorVariableScopeTest {

  @Test
  void reportsAVariableDeclaredAgainWhileInScope(@TempDir final Path sdk) throws Exception {
    final Path tests = Path.of(getClass().getResource("/eforms-sdk-tests/efx-2").toURI());
    try (Stream<Path> files = Files.walk(tests)) {
      for (final Path file : files.toList()) {
        Files.copy(file, sdk.resolve(tests.relativize(file).toString()),
            StandardCopyOption.REPLACE_EXISTING);
      }
    }
    final Path viewTemplates = sdk.resolve("view-templates");
    Files.writeString(viewTemplates.resolve("view-templates.json"), Files
        .readString(viewTemplates.resolve("view-templates.json"))
        .replace("\"_label\" : \"view|name|2\"\n  }]",
            "\"_label\" : \"view|name|2\"\n  }, {\n    \"id\" : \"3\",\n"
                + "    \"filename\" : \"3.efx\",\n"
                + "    \"description\" : \"Declares a variable again while it is in scope\",\n"
                + "    \"_noticeSubtypeIds\" : [ \"1\" ],\n"
                + "    \"_label\" : \"view|name|3\"\n  }]"));
    Files.writeString(viewTemplates.resolve("3.efx"), "// View 3\n"
        + "1 WITH ND-Root, text:$x = BT-02-notice DISPLAY a;\n"
        + "\t2 WITH ND-Root, text:$x = BT-01-notice DISPLAY b: ${$x};\n");

    final List<ValidationResult> errors = new EfxValidator(sdk).validateTemplates().getErrors()
        .stream().filter(error -> error.getMessage().contains("already declared")).toList();

    assertEquals(1, errors.size());
    assertTrue(errors.get(0).getMessage().contains("$x"));
  }
}
