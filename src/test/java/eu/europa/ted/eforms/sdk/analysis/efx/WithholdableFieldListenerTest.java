package eu.europa.ted.eforms.sdk.analysis.efx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.antlr.v4.runtime.CharStreams;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import eu.europa.ted.eforms.sdk.analysis.efx.WithholdableFieldListener.Warning;
import eu.europa.ted.eforms.sdk.analysis.SdkAnalyzerSymbolResolver;
import eu.europa.ted.efx.model.LineMap;

class WithholdableFieldListenerTest {

  private static SdkAnalyzerSymbolResolver symbols;

  @BeforeAll
  static void loadSdk() throws Exception {
    final Path sdk = Path.of(WithholdableFieldListenerTest.class.getResource("/eforms-sdk-tests/efx-2").toURI());
    symbols = new SdkAnalyzerSymbolResolver("2.0", sdk);
  }

  private static List<Warning> check(final String template, final String field) {
    return WithholdableFieldListener.warningsOf(CharStreams.fromString(template + "\n"),
        new LineMap(), field::equals, symbols);
  }

  @ParameterizedTest
  @ValueSource(strings = {"BT-03-notice", "BT-02-notice@listName", "notice.noticeType@listName",
      ".formType", "notice.formType", "Notice.formType"})
  void warnsForTheSameFieldInEitherNotation(final String reference) {
    final String template = "WITH notice DISPLAY ${concat(" + reference + ", '')};";
    final List<Warning> warnings = check(template, "BT-03-notice");
    assertEquals(1, warnings.size());
    assertEquals("BT-03-notice", warnings.get(0).getFieldId());
    assertEquals("line 1:" + template.indexOf(reference), warnings.get(0).getPosition());
  }

  @ParameterizedTest
  @ValueSource(strings = {"WITH BT-02-notice DISPLAY ${concat(@listName, '')};",
      "WITH notice.noticeType DISPLAY ${concat(this@listName, '')};",
      "WITH context:$n = notice DISPLAY ${concat($n::BT-02-notice@listName, '')};"})
  void warnsOnceForTheAttributeFieldFromEachContext(final String template) {
    var warnings = check(template, "BT-03-notice");
    assertEquals(1, warnings.size());
    assertEquals("BT-03-notice", warnings.getFirst().getFieldId());
    assertTrue(check(template, "BT-02-notice").isEmpty());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "#{field|name|.formType}", "#{name|notice.noticeType@listName}",
      "${.formType:isWithholdable}", "${BT-02-notice@listName:privacyCode}"})
  void aMentionDoesNotDisplayAFieldValue(final String content) {
    var template = "WITH notice DISPLAY " + content + ";";
    assertTrue(check(template, "BT-03-notice").isEmpty());
    assertTrue(check(template, "BT-02-notice").isEmpty());
  }

  @ParameterizedTest
  @ValueSource(strings = {"WITH notice DISPLAY ${.formType};",
      "WITH notice DISPLAY ${notice.noticeType@listName};",
      "WITH BT-02-notice DISPLAY ${@listName};",
      "WITH context:$n = notice DISPLAY ${$n::BT-02-notice@listName};",
      "WITH notice DISPLAY ${.formType:isMasked};",
      "WITH notice UNLESS MASKED .formType DISPLAY x: ${concat(BT-03-notice, '')};",
      "WITH notice WHEN MASKED BT-02-notice@listName DISPLAY x OTHERWISE DISPLAY ${concat(.formType, '')};",
      "WITH notice UNLESS MASKED .noticeType@listName DISPLAY x: ${concat(.formType, '')};"})
  void leavesProtectedValuesAloneInEitherNotation(final String template) {
    assertEquals(List.of(), check(template, "BT-03-notice"));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH notice.legalBases DISPLAY x;\n\tDISPLAY y;\n\tWITH .identifier DISPLAY ${concat(this, '')};",
      "WITH LocalLegalBasis DISPLAY ${concat(.identifier, '')};",
      "WITH context:$b = notice.legalBases DISPLAY ${concat($b.identifier, '')};",
      "WITH notice DISPLAY ${for context:$b in .legalBases return concat($b.identifier, '')};",
      "WITH notice DISPLAY ${concat(.legalBases[at 1].identifier, '')};"})
  void readsTheFieldInTheSelectedContext(final String template) {
    final List<Warning> warnings = check(template, "BT-01(c)-Procedure");
    assertEquals(1, warnings.size());
    assertEquals("BT-01(c)-Procedure", warnings.get(0).getFieldId());
  }

  private static List<Warning> warningsOf(final String template) {
    return WithholdableFieldListener.warningsOf(
        CharStreams.fromString("// View\n" + template + "\n"), new LineMap(),
        Set.of("BT-1-Withheld", "BT-3-Withheld"));
  }

  @Test
  void delimitedIdsUseTheSameMetadataAsBareIds() {
    var template = "WITH `ND-Root` DISPLAY ${concat(`BT-03-notice`, '')};";
    assertEquals(1, check(template, "BT-03-notice").size());
    var line = "WITH `ND-Root` DISPLAY ${concat(`BT-1-Withheld`, '')};";
    assertEquals(1, warningsOf(line).size());
    assertTrue(warningsOf(line.replace("DISPLAY", "UNLESS MASKED `BT-1-Withheld` DISPLAY")).isEmpty());
  }

  @Test
  void nodeIdsAndMentionsAreNeverReadAsFieldValues() {
    String line = "WITH context:$n = ND-Root DISPLAY #{node|name|ND-Root} "
        + "${concat($n::ND-Root@languageID, BT-03-notice)};";
    assertTrue(check(line, "ND-Root").isEmpty());
    assertEquals(1, check(line, "BT-03-notice").size());
  }

  @Test
  void aNavigationDisplaysOnlyItsTargetOrTheLinkedField() {
    String value = "WITH ND-Root DISPLAY ${concat(BT-1-Withheld[at 1] -> BT-3-Withheld, '')};";
    var warnings = warningsOf(value);
    assertEquals(1, warnings.size());
    assertEquals("BT-3-Withheld", warnings.getFirst().getFieldId());
    assertTrue(warningsOf(value.replace("BT-3-Withheld", "BT-3-Withheld:justificationCode")).isEmpty());
  }

  @ParameterizedTest
  @ValueSource(strings = {"BT-03-notice", "BT-02-notice@listName", ".formType", "notice.noticeType@listName"})
  void aSelectedFieldOnlyWarnsWhenItsValueIsUsedInACalculation(String field) {
    var selected = field + "[at 1]";
    assertTrue(check("WITH notice DISPLAY ${" + selected + ":rawValue};", "BT-03-notice").isEmpty());
    assertTrue(check("WITH notice DISPLAY ${" + selected + ":isMasked};", "BT-03-notice").isEmpty());
    assertTrue(check("WITH notice DISPLAY ${string(" + selected + ":publicationDate)};", "BT-03-notice").isEmpty());
    assertEquals(1, check("WITH notice DISPLAY ${concat(" + selected + ":rawValue, '')};", "BT-03-notice").size());
  }

  @Test
  void aContextVariableDisplaysTheSameProtectedFieldAsItsDeclaration() {
    String start = "WITH context:$type = notice.formType ";
    assertTrue(check(start + "DISPLAY ${$type};", "BT-03-notice").isEmpty());
    assertTrue(check(start + "DISPLAY ${$type:rawValue};", "BT-03-notice").isEmpty());
    assertTrue(check(start + "UNLESS MASKED $type DISPLAY x: ${concat($type, '')};", "BT-03-notice").isEmpty());
    assertEquals(1, check(start + "DISPLAY ${concat($type, '')};", "BT-03-notice").size());
    assertEquals(1, check(start + "DISPLAY test;\n\tWITH context:$copy = $type DISPLAY ${concat($copy, '')};",
        "BT-03-notice").size());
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
    final List<Warning> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertEquals("line 2:" + template.lastIndexOf("BT-1-Withheld"), warnings.get(0).getPosition());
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
    final String template =
        "WITH ND-Root WHEN BT-1-Withheld == 'x' DISPLAY ${concat(BT-1-Withheld, 'y')};";
    final List<Warning> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertEquals("line 2:" + template.lastIndexOf("BT-1-Withheld"), warnings.get(0).getPosition());
  }

  @Test
  void warnsInWhatOtherwiseDisplays() {
    final String template = "WITH ND-Root WHEN BT-1-Withheld == 'x' DISPLAY text "
        + "OTHERWISE DISPLAY ${concat(BT-1-Withheld, 'y')};";
    final List<Warning> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertEquals("line 2:" + template.lastIndexOf("BT-1-Withheld"), warnings.get(0).getPosition());
  }

  @Test
  void warnsInWhatAWhenInvokes() {
    final String template = "WITH ND-Root WHEN BT-1-Withheld == 'x' INVOKE t(BT-1-Withheld);";
    final List<Warning> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertEquals("line 2:" + template.lastIndexOf("BT-1-Withheld"), warnings.get(0).getPosition());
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
    final List<Warning> warnings = warningsOf(
        "WITH ND-Root DISPLAY ${string-length(BT-1-Withheld:preferredLanguageText)};");
    assertEquals(1, warnings.size());
    assertEquals("BT-1-Withheld", warnings.get(0).getFieldId());
  }

  @Test
  void warnsForAFieldWithAPredicateUsedInAnExpression() {
    final List<Warning> warnings =
        warningsOf("WITH ND-Root DISPLAY ${concat(BT-1-Withheld[BT-3-Withheld == 'a'], 'x')};");
    assertEquals(1, warnings.size());
    assertEquals("BT-1-Withheld", warnings.get(0).getFieldId());
  }

  @Test
  void doesNotWarnForTheFieldAfterWith() {
    assertEquals(0, warningsOf("WITH BT-1-Withheld DISPLAY $value;").size());
  }

  @Test
  void warnsWhereAVariableDeclaredAfterTheFieldAfterWithIsDisplayed() {
    final String template =
        "WITH BT-1-Withheld[BT-3-Withheld == 'a'], text:$x = BT-3-Withheld DISPLAY ${$x};";
    final List<Warning> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertEquals("line 2:" + template.lastIndexOf("$x"), warnings.get(0).getPosition());
  }

  @Test
  void warnsForTheFieldAfterWithUsedInAnExpression() {
    final String template = "WITH BT-1-Withheld DISPLAY ${concat(BT-1-Withheld, 'x')};";
    final List<Warning> warnings = warningsOf(template);
    assertEquals(1, warnings.size());
    assertEquals("line 2:" + template.lastIndexOf("BT-1-Withheld"), warnings.get(0).getPosition());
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
    final List<Warning> warnings = warningsOf("WITH ND-Root WHEN MASKED BT-1-Withheld DISPLAY x "
        + "OTHERWISE DISPLAY ${concat(BT-3-Withheld, 'x')};");
    assertEquals(1, warnings.size());
    assertEquals("BT-3-Withheld", warnings.get(0).getFieldId());
  }

  @Test
  void warnsForAFieldNamedAfterMaskedOnAnotherLine() {
    final List<Warning> warnings = warningsOf("WITH ND-Root WHEN MASKED BT-1-Withheld DISPLAY x "
        + "OTHERWISE DISPLAY ${format-number(BT-1-Withheld, '#')};\n"
        + "WITH ND-Root DISPLAY ${format-number(BT-1-Withheld, '#')};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).getPosition().startsWith("line 3:"));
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
    final List<Warning> warnings = warningsOf(
        "WITH ND-Root, text*:$x = distinct-values(BT-1-Withheld), text*:$y = distinct-values("
            + "BT-3-Withheld) UNLESS MASKED BT-1-Withheld DISPLAY x: ${$x} ${$y};");
    assertEquals(1, warnings.size());
    assertEquals("BT-3-Withheld", warnings.get(0).getFieldId());
  }

  @Test
  void warnsInTheWithPartOfALineWithoutMasked() {
    final List<Warning> warnings = warningsOf(
        "WITH ND-Root, text*:$x = distinct-values(BT-1-Withheld) UNLESS MASKED BT-1-Withheld "
            + "DISPLAY x: ${$x};\n"
            + "WITH ND-Root, text*:$x = distinct-values(BT-1-Withheld) DISPLAY x: ${$x};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).getPosition().startsWith("line 3:"));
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
    final List<Warning> warnings = warningsOf("WITH ND-Root, text*:$x = BT-1-Withheld DISPLAY a;\n"
        + "\tWITH ND-Root DISPLAY b: ${$x};");
    assertEquals(1, warnings.size());
    assertTrue(warnings.get(0).getPosition().startsWith("line 3:"));
    assertEquals(Optional.of("$x"), warnings.get(0).getIdentifier());
    assertEquals("BT-1-Withheld", warnings.get(0).getFieldId());
  }

  @Test
  void warnsWhereALineDisplaysAVariableComputedFromAnother() {
    final List<Warning> warnings = warningsOf("WITH ND-Root, text*:$x = BT-1-Withheld DISPLAY a;\n"
        + "\tWITH ND-Root, text:$y = concat($x, 'a') DISPLAY b: ${$y};");
    assertEquals(1, warnings.size());
    assertEquals(Optional.of("$y"), warnings.get(0).getIdentifier());
    assertEquals("BT-1-Withheld", warnings.get(0).getFieldId());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root DISPLAY ${preferred-language-text(BT-1-Withheld)};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld:rawValue};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld[at 1]};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld[BT-3-Withheld == 'a'][at 1]};",
      "WITH ND-Root DISPLAY ${/BT-1-Withheld};",
      "WITH context:$c = ND-Root DISPLAY ${$c::BT-1-Withheld};"})
  void doesNotWarnForTheValueOfAFieldThatTheViewerDisplays(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @Test
  void warnsForAFieldInParentheses() {
    final List<Warning> warnings = warningsOf("WITH ND-Root DISPLAY ${(BT-1-Withheld)};");
    assertEquals(1, warnings.size());
    assertEquals("BT-1-Withheld", warnings.get(0).getFieldId());
  }

  @Test
  void warnsWhereALineDisplaysTheVariableOfAnIteration() {
    final List<Warning> warnings = warningsOf("WITH ND-Root DISPLAY "
        + "${string-join(for text:$x in BT-1-Withheld return concat($x, '!'), ', ')};");
    assertEquals(1, warnings.size());
    assertEquals(Optional.of("$x"), warnings.get(0).getIdentifier());
    assertEquals("BT-1-Withheld", warnings.get(0).getFieldId());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root, text:$x = BT-1-Withheld DISPLAY a;\n"
          + "WITH ND-Root DISPLAY ${string-join(for text:$x in BT-2-Other return $x, ', ')};",
      "WITH ND-Root, text:$x = BT-1-Withheld DISPLAY a;\n"
          + "WITH ND-Root DISPLAY ${some text:$x in BT-2-Other satisfies $x == 'a'};",
      "--- TEMPLATE first ---\n"
          + "WITH ND-Root, text:$x = BT-1-Withheld DISPLAY a;\n"
          + "--- TEMPLATE second ---\n"
          + "LET text:$x;\n"
          + "WITH ND-Root DISPLAY ${concat($x, '!')};\n"
          + "--- MAIN ---\n"
          + "WITH ND-Root DISPLAY b;"})
  void doesNotWarnForANameDeclaredAgainByAnIterationOrAParameter(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root DISPLAY ${concat(BT-1-Withheld, 'a')};",
      "* WITH ND-Root DISPLAY ${concat(BT-1-Withheld, 'a')};",
      "1 WITH ND-Root DISPLAY ${concat(BT-1-Withheld, 'a')};",
      "WITH ND-Root INVOKE t(concat(BT-1-Withheld, 'a'));",
      "WITH ND-Root DISPLAY a;\n--- HEADER ---\n"
          + "#HEADING WITH ND-Root DISPLAY ${concat(BT-1-Withheld, 'a')};",
      "LET text:$g = BT-1-Withheld;\nWITH ND-Root DISPLAY ${concat($g, 'a')};",
      "--- TEMPLATE t ---\nWITH ND-Root DISPLAY ${concat(BT-1-Withheld, 'a')};\n"
          + "--- MAIN ---\nWITH ND-Root DISPLAY b;"})
  void warnsInEveryKindOfLine(final String template) {
    assertEquals(1, warningsOf(template).size());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "* WITH ND-Root UNLESS MASKED BT-1-Withheld DISPLAY x: ${concat(BT-1-Withheld, 'a')};\n"
          + "* WITH ND-Root DISPLAY ${concat(BT-1-Withheld, 'a')};",
      "WITH ND-Root DISPLAY a;\n--- HEADER ---\n"
          + "#HEADING WITH ND-Root WHEN MASKED BT-1-Withheld DISPLAY x OTHERWISE DISPLAY "
          + "${concat(BT-1-Withheld, 'a')};\n"
          + "#TITLE WITH ND-Root DISPLAY ${concat(BT-1-Withheld, 'a')};"})
  void endsWhatALineNamesAfterMaskedWithTheLine(final String template) {
    assertEquals(1, warningsOf(template).size());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root DISPLAY ${BT-1-Withheld:rawValue[at 1]};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld:preferredLanguageText[at 1]};",
      "WITH ND-Root DISPLAY ${preferred-language(BT-1-Withheld)};",
      "WITH ND-Root DISPLAY ${BT-1-Withheld@currencyID};",
      "WITH ND-Root DISPLAY ${if TRUE then BT-1-Withheld else ''};",
      "WITH ND-Root DISPLAY ${some text:$x in BT-2-Other satisfies BT-1-Withheld == $x};"})
  void warnsForAValueThatTheViewerDoesNotHide(final String template) {
    assertEquals(1, warningsOf(template).size());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root, text:$v = string-join(for text:$x in BT-1-Withheld return $x, ',') "
          + "DISPLAY ${$v};",
      "WITH ND-Root DISPLAY "
          + "${string-join(for text:$x in BT-1-Withheld, text:$y in $x return $y, ',')};",
      "WITH ND-Root DISPLAY "
          + "${string-join(for context:$o in BT-1-Withheld return string($o), ',')};",
      "WITH context:$c = BT-1-Withheld DISPLAY ${concat($c, '!')};",
      "LET $d INDEX BT-1-Withheld BY BT-2-Other;\nWITH ND-Root DISPLAY ${$d[of 'a']};",
      "LET $d INDEX BT-1-Withheld[at 1] BY BT-2-Other;\nWITH ND-Root DISPLAY ${$d[of 'a']};",
      "LET text:?f() = concat(BT-1-Withheld, 'a');\nWITH ND-Root DISPLAY ${?f()};"})
  void warnsForTheFieldsThatAVariableHolds(final String template) {
    assertEquals(1, warningsOf(template).size());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root DISPLAY "
          + "${string-join(for context:$o in BT-1-Withheld return $o::BT-2-Other, ', ')};",
      "WITH ND-Root, text:$x = BT-1-Withheld DISPLAY a;\n"
          + "WITH ND-Root DISPLAY ${every text:$x in BT-2-Other satisfies $x == 'a'};",
      "WITH ND-Root, text:$x = BT-1-Withheld DISPLAY a;\n"
          + "WITH context:$x = ND-Root DISPLAY ${concat($x::BT-2-Other, '!')};",
      "LET $d INDEX BT-1-Withheld BY BT-2-Other;\n"
          + "WITH ND-Root UNLESS MASKED BT-1-Withheld DISPLAY x: ${$d[of 'a']};",
      "WITH ND-Root DISPLAY ${string(BT-1-Withheld:publicationDate)};",
      "WITH ND-Root DISPLAY ${concat(BT-2-Other[at BT-3-Withheld], '')};",
      "WITH ND-Root DISPLAY ${if BT-1-Withheld == 'a' then 'x' else 'y'};",
      "LET $d INDEX BT-2-Other BY BT-1-Withheld;\nWITH ND-Root DISPLAY ${$d[of 'a']};",
      "LET $d INDEX BT-2-Other BY 'a';\nWITH ND-Root DISPLAY ${$d[of BT-1-Withheld][at 1]};",
      "LET text:?n() = BT-1-Withheld;\nWITH ND-Root WHEN ?n() == 'x' DISPLAY y;",
      "LET text:?n() = BT-1-Withheld;\n"
          + "WITH ND-Root UNLESS MASKED BT-1-Withheld DISPLAY x: ${?n()};"})
  void doesNotWarnWhereNoValueOfAFieldThatCanBeWithheldIsDisplayed(final String template) {
    assertEquals(0, warningsOf(template).size());
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "WITH ND-Root[at 1] DISPLAY ${concat(BT-1-Withheld, '')};",
      "WITH ND-Root DISPLAY ${concat(BT-2-Other[at 1], BT-1-Withheld)};",
      "WITH ND-Root UNLESS MASKED BT-1-Withheld[at 1] DISPLAY x: ${concat(BT-3-Withheld, '')};",
      "WITH ND-Root DISPLAY ${concat(BT-2-Other[at BT-2-Other[at 1]], BT-1-Withheld)};"})
  void warnsAgainAfterAnIndex(final String template) {
    assertEquals(1, warningsOf(template).size());
  }

  @Test
  void reportsTheWarningsOfALineInTheirOrder() {
    final String template =
        "WITH ND-Root DISPLAY ${concat(BT-1-Withheld, BT-3-Withheld, BT-1-Withheld)};";
    final List<Warning> warnings = warningsOf(template);
    assertEquals(3, warnings.size());
    assertEquals("BT-1-Withheld", warnings.get(0).getFieldId());
    assertEquals("BT-3-Withheld", warnings.get(1).getFieldId());
    assertEquals("BT-1-Withheld", warnings.get(2).getFieldId());
  }

  @Test
  void writesTheMessageOfAWarningInOnePlace() {
    final List<Warning> warnings = warningsOf("WITH ND-Root, text:$x = BT-1-Withheld DISPLAY a;\n"
        + "\tWITH ND-Root DISPLAY ${concat($x, BT-3-Withheld)};");
    assertEquals(List.of(
        "line 3:31 Field 'BT-1-Withheld' can be withheld from publication, but this line uses its "
            + "value through '$x' in an expression, where a viewer cannot hide it.",
        "line 3:35 Field 'BT-3-Withheld' can be withheld from publication, but this line uses its "
            + "value in an expression, where a viewer cannot hide it."),
        warnings.stream().map(Warning::getMessage).toList());
  }
}
