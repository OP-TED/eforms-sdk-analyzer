package eu.europa.ted.eforms.sdk.analysis.efx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import eu.europa.ted.efx.sdk2.EfxErrorReportingLexer;
import eu.europa.ted.efx.sdk2.EfxErrorStrategy;
import eu.europa.ted.efx.sdk2.EfxParser;

class WithholdableFieldListenerTest {

  private static List<String> warningsOf(final String template) {
    final EfxParser parser =
        new EfxParser(new CommonTokenStream(new EfxErrorReportingLexer(CharStreams.fromString(
            "// View\n" + template + "\n"))));
    parser.setErrorHandler(new EfxErrorStrategy());
    final WithholdableFieldListener listener =
        new WithholdableFieldListener(Set.of("BT-1-Withheld", "BT-3-Withheld"));
    ParseTreeWalker.DEFAULT.walk(listener, parser.templateFile());
    return listener.getWarnings();
  }

  @Test
  void warnsForAFieldThatCanBeWithheld() {
    assertEquals(1, warningsOf("WITH ND-Root DISPLAY ${concat(BT-1-Withheld, ' form')};").size());
  }

  @Test
  void doesNotWarnForAFieldThatCannotBeWithheld() {
    assertEquals(0, warningsOf("WITH ND-Root DISPLAY ${concat(BT-2-Other, ' form')};").size());
  }

  @Test
  void warnsForEachReference() {
    assertEquals(2,
        warningsOf("WITH ND-Root DISPLAY ${concat(BT-1-Withheld, ' ', BT-1-Withheld)};").size());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root DISPLAY ${BT-1-Withheld is present};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld is not present};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld is empty};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld is not empty};",
      "WITH ND-Root DISPLAY ${count(BT-1-Withheld) > 1};",
      "WITH ND-Root DISPLAY ${empty(BT-1-Withheld)};"})
  void doesNotWarnWhereTheWarningIsSuppressed(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @Test
  void warnsAgainAfterTheConstructThatSuppressedTheWarning() {
    final String template = "WITH ND-Root DISPLAY "
        + "${count(BT-1-Withheld[BT-1-Withheld is present]) > 1 and BT-1-Withheld == 'x'};";
    final List<String> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 2:" + template.lastIndexOf("BT-1-Withheld") + " "));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root[BT-3-Withheld == 'a'] DISPLAY form;",
      "WITH ND-Root DISPLAY ${BT-1-Withheld[BT-3-Withheld == 'a'] is present};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld[BT-3-Withheld == 'a']};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld[BT-3-Withheld == 'a']:preferredLanguageText};"})
  void doesNotWarnInsideAPredicate(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @Test
  void doesNotWarnInTheConditionOfAWhenButInWhatItDisplays() {
    final String template = "WITH ND-Root WHEN BT-1-Withheld == 'x' DISPLAY ${concat(BT-1-Withheld, 'y')};";
    final List<String> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 2:" + template.lastIndexOf("BT-1-Withheld") + " "));
  }

  @Test
  void warnsInWhatOtherwiseDisplays() {
    final String template = "WITH ND-Root WHEN BT-1-Withheld == 'x' DISPLAY text "
        + "OTHERWISE DISPLAY ${concat(BT-1-Withheld, 'y')};";
    final List<String> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 2:" + template.lastIndexOf("BT-1-Withheld") + " "));
  }

  @Test
  void warnsInWhatAWhenInvokes() {
    final String template = "WITH ND-Root WHEN BT-1-Withheld == 'x' INVOKE t(BT-1-Withheld);";
    final List<String> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 2:" + template.lastIndexOf("BT-1-Withheld") + " "));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root DISPLAY ${BT-1-Withheld|2};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld|2 no-unit};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld|medium};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld|no-unit};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld|no-formatting};"})
  void doesNotWarnForAFieldDisplayedWithFormatOptions(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @Test
  void doesNotWarnForAFieldDisplayedInThePreferredLanguage() {
    assertEquals(0,
        warningsOf("WITH ND-Root DISPLAY ${BT-1-Withheld:preferredLanguageText};").size());
  }

  @Test
  void warnsForTheTextInThePreferredLanguageUsedInAnExpression() {
    final List<String> warnings = warningsOf(
        "WITH ND-Root DISPLAY ${string-length(BT-1-Withheld:preferredLanguageText)};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).contains("'BT-1-Withheld'"));
  }

  @Test
  void warnsForAFieldWithAPredicateUsedInAnExpression() {
    final List<String> warnings =
        warningsOf("WITH ND-Root DISPLAY ${concat(BT-1-Withheld[BT-3-Withheld == 'a'], 'x')};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).contains("'BT-1-Withheld'"));
  }

  @Test
  void doesNotWarnForTheFieldAfterWith() {
    assertEquals(0, warningsOf("WITH BT-1-Withheld DISPLAY $value;").size());
  }

  @Test
  void warnsWhereAVariableDeclaredAfterTheFieldAfterWithIsDisplayed() {
    final String template =
        "WITH BT-1-Withheld[BT-3-Withheld == 'a'], text:$x = BT-3-Withheld DISPLAY ${$x};";
    final List<String> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 2:" + template.lastIndexOf("$x") + " "));
  }

  @Test
  void warnsForTheFieldAfterWithUsedInAnExpression() {
    final String template = "WITH BT-1-Withheld DISPLAY ${concat(BT-1-Withheld, 'x')};";
    final List<String> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 2:" + template.lastIndexOf("BT-1-Withheld") + " "));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root WHEN MASKED BT-1-Withheld DISPLAY #{name} "
          + "OTHERWISE DISPLAY ${format-number(BT-1-Withheld, '#')};",
      "WITH ND-Root WHEN MASKED BT-1-Withheld, BT-3-Withheld DISPLAY #{name} "
          + "OTHERWISE DISPLAY ${concat(BT-1-Withheld, BT-3-Withheld)};",
      "WITH ND-Root UNLESS MASKED BT-1-Withheld DISPLAY x: ${string(BT-1-Withheld)};"})
  void doesNotWarnForTheFieldsNamedAfterMasked(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @Test
  void warnsForAFieldNotNamedAfterMasked() {
    final List<String> warnings = warningsOf("WITH ND-Root WHEN MASKED BT-1-Withheld DISPLAY x "
        + "OTHERWISE DISPLAY ${concat(BT-3-Withheld, 'x')};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).contains("'BT-3-Withheld'"));
  }

  @Test
  void warnsForAFieldNamedAfterMaskedOnAnotherLine() {
    final List<String> warnings = warningsOf("WITH ND-Root WHEN MASKED BT-1-Withheld DISPLAY x "
        + "OTHERWISE DISPLAY ${format-number(BT-1-Withheld, '#')};\n"
        + "WITH ND-Root DISPLAY ${format-number(BT-1-Withheld, '#')};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 3:"));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root, text:$x = string(BT-1-Withheld) "
          + "WHEN MASKED BT-1-Withheld DISPLAY #{name} OTHERWISE DISPLAY #{name}: ${$x};",
      "WITH ND-Root, text*:$x = distinct-values(BT-1-Withheld) "
          + "UNLESS MASKED BT-1-Withheld DISPLAY x: ${$x};"})
  void doesNotWarnForTheFieldsNamedAfterMaskedInTheWithPart(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @Test
  void warnsWhereAVariableOfAFieldNotNamedAfterMaskedIsDisplayed() {
    final List<String> warnings = warningsOf(
        "WITH ND-Root, text*:$x = distinct-values(BT-1-Withheld), text*:$y = distinct-values("
            + "BT-3-Withheld) UNLESS MASKED BT-1-Withheld DISPLAY x: ${$x} ${$y};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).contains("'BT-3-Withheld'"));
  }

  @Test
  void warnsInTheWithPartOfALineWithoutMasked() {
    final List<String> warnings = warningsOf(
        "WITH ND-Root, text*:$x = distinct-values(BT-1-Withheld) UNLESS MASKED BT-1-Withheld "
            + "DISPLAY x: ${$x};\n"
            + "WITH ND-Root, text*:$x = distinct-values(BT-1-Withheld) DISPLAY x: ${$x};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 3:"));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root, text*:$x = BT-1-Withheld DISPLAY a;\n"
          + "\tWITH ND-Root DISPLAY b: ${count(($x))};",
      "WITH ND-Root, text*:$x = BT-1-Withheld DISPLAY a;\n"
          + "\tWITH ND-Root UNLESS MASKED BT-1-Withheld DISPLAY b: ${$x};",
      "WITH ND-Root, text*:$x = BT-1-Withheld DISPLAY a;\n"
          + "WITH ND-Root, text*:$x = BT-2-Other DISPLAY b: ${$x};"})
  void doesNotWarnForAVariableThatNoLineDisplaysUnmasked(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @Test
  void warnsWhereALineDisplaysAVariableThatHoldsTheValueOfAField() {
    final List<String> warnings = warningsOf("WITH ND-Root, text*:$x = BT-1-Withheld DISPLAY a;\n"
        + "\tWITH ND-Root DISPLAY b: ${$x};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).startsWith("line 3:"));
    assertTrue(warnings.get(0).contains("'$x'"));
    assertTrue(warnings.get(0).contains("'BT-1-Withheld'"));
  }

  @Test
  void warnsWhereALineDisplaysAVariableComputedFromAnother() {
    final List<String> warnings = warningsOf("WITH ND-Root, text*:$x = BT-1-Withheld DISPLAY a;\n"
        + "\tWITH ND-Root, text:$y = concat($x, 'a') DISPLAY b: ${$y};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).contains("'$y'"));
    assertTrue(warnings.get(0).contains("'BT-1-Withheld'"));
  }
}
