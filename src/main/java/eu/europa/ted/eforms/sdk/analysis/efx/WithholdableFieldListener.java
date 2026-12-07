package eu.europa.ted.eforms.sdk.analysis.efx;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.antlr.v4.runtime.Token;
import eu.europa.ted.efx.sdk2.EfxBaseListener;
import eu.europa.ted.efx.sdk2.EfxParser.BulletedLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.ComputedExpressionBlockContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.CountFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.DisplayHeadingTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.DisplayNormalTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.EmptinessConditionContext;
import eu.europa.ted.efx.sdk2.EfxParser.EmptyFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.GlobalDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeaderHeadingTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeaderNormalTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeadingLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.InvokeTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.InvokingLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.NormalLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.PredicateContext;
import eu.europa.ted.efx.sdk2.EfxParser.PredicateOrLookupExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.PreferredLanguageTextExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.PresenceConditionContext;
import eu.europa.ted.efx.sdk2.EfxParser.SimpleFieldReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.TypedVariableInitializerContext;
import eu.europa.ted.efx.sdk2.EfxParser.VariableReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenHeadingTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenInvokeTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenNormalTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.WithholdableFieldsContext;

/**
 * Walks an EFX-2 view template and warns about every reference to a field that can be withheld
 * from publication, unless the warning is suppressed where the reference is written. It is
 * suppressed inside {@code is present}, {@code is empty}, {@code count} and {@code empty}, which
 * ask whether a field is there or how many times, and a field that is withheld is still there,
 * in the condition of a WHEN, which only chooses what the line displays, and inside a predicate,
 * which only chooses which nodes or values an expression uses. It is not suppressed in what a WHEN
 * displays or invokes. A block that displays a field in the
 * preferred language, {@code ${F:preferredLanguageText}}, or a field with a predicate,
 * {@code ${F[pred]}}, suppresses it too: the viewer hides it. So does the field after WITH, which
 * reaches the screen only through {@code $value} or another reference. A variable holds the fields
 * whose value it is declared with, and warns for them where a line uses it, not where it is
 * declared. The fields that a line names after {@code WHEN MASKED} or {@code UNLESS MASKED} do not
 * warn anywhere in that line.
 */
public class WithholdableFieldListener extends EfxBaseListener {

  private final Set<String> withholdableFields;
  private final List<String> warnings = new ArrayList<>();

  /**
   * Whether the warning is suppressed where the walk is: the top of the stack. Each rule that
   * suppresses it pushes on enter and pops on exit. An empty stack does not suppress it.
   */
  private final Deque<Boolean> suppress = new ArrayDeque<>();

  /** The fields that the line being walked names after MASKED. */
  private final Set<String> maskedFieldsOfTheLine = new HashSet<>();

  /**
   * The warnings of the line being walked, by field. The line can name fields after MASKED once
   * its WITH part is walked, so its warnings are kept until the line ends.
   */
  private final Map<String, List<String>> warningsOfTheLine = new LinkedHashMap<>();

  /** The fields that can be withheld whose value each variable holds, by name of variable. */
  private final Map<String, Set<String>> fieldsOfVariables = new HashMap<>();

  /**
   * The fields whose value the variable being declared holds: the top of the stack. A declaration
   * pushes them on enter and pops them on exit. An empty stack is outside any declaration.
   */
  private final Deque<Set<String>> fieldsOfTheDeclaredVariable = new ArrayDeque<>();

  public WithholdableFieldListener(final Set<String> withholdableFields) {
    this.withholdableFields = withholdableFields;
  }

  /**
   * @return the warnings, each starting with the position of the reference, as "line 3:12"
   */
  public List<String> getWarnings() {
    return this.warnings;
  }

  @Override
  public void enterPresenceCondition(final PresenceConditionContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitPresenceCondition(final PresenceConditionContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterEmptinessCondition(final EmptinessConditionContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitEmptinessCondition(final EmptinessConditionContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterCountFunction(final CountFunctionContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitCountFunction(final CountFunctionContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterEmptyFunction(final EmptyFunctionContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitEmptyFunction(final EmptyFunctionContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterWhenNormalTemplate(final WhenNormalTemplateContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitWhenNormalTemplate(final WhenNormalTemplateContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterWhenHeadingTemplate(final WhenHeadingTemplateContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitWhenHeadingTemplate(final WhenHeadingTemplateContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterWhenInvokeTemplate(final WhenInvokeTemplateContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitWhenInvokeTemplate(final WhenInvokeTemplateContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterDisplayNormalTemplate(final DisplayNormalTemplateContext ctx) {
    this.suppress.push(false);
  }

  @Override
  public void exitDisplayNormalTemplate(final DisplayNormalTemplateContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterDisplayHeadingTemplate(final DisplayHeadingTemplateContext ctx) {
    this.suppress.push(false);
  }

  @Override
  public void exitDisplayHeadingTemplate(final DisplayHeadingTemplateContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterInvokeTemplate(final InvokeTemplateContext ctx) {
    this.suppress.push(false);
  }

  @Override
  public void exitInvokeTemplate(final InvokeTemplateContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterContextDeclaration(final ContextDeclarationContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitContextDeclaration(final ContextDeclarationContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterComputedExpressionBlock(final ComputedExpressionBlockContext ctx) {
    this.suppress.push(ctx.expression() instanceof PreferredLanguageTextExpressionContext
        || ctx.expression() instanceof PredicateOrLookupExpressionContext);
  }

  @Override
  public void exitComputedExpressionBlock(final ComputedExpressionBlockContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterPredicate(final PredicateContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitPredicate(final PredicateContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void exitNormalLine(final NormalLineContext ctx) {
    this.endLine();
  }

  @Override
  public void exitBulletedLine(final BulletedLineContext ctx) {
    this.endLine();
  }

  @Override
  public void exitHeadingLine(final HeadingLineContext ctx) {
    this.endLine();
  }

  @Override
  public void exitInvokingLine(final InvokingLineContext ctx) {
    this.endLine();
  }

  @Override
  public void exitHeaderNormalTemplate(final HeaderNormalTemplateContext ctx) {
    this.endLine();
  }

  @Override
  public void exitHeaderHeadingTemplate(final HeaderHeadingTemplateContext ctx) {
    this.endLine();
  }

  @Override
  public void exitGlobalDeclaration(final GlobalDeclarationContext ctx) {
    this.endLine();
  }

  @Override
  public void enterTypedVariableInitializer(final TypedVariableInitializerContext ctx) {
    final Set<String> fields = new HashSet<>();
    this.fieldsOfVariables.put(ctx.variableName.getText(), fields);
    this.fieldsOfTheDeclaredVariable.push(fields);
  }

  @Override
  public void exitTypedVariableInitializer(final TypedVariableInitializerContext ctx) {
    this.fieldsOfTheDeclaredVariable.pop();
  }

  @Override
  public void enterWithholdableFields(final WithholdableFieldsContext ctx) {
    ctx.withholdableField().forEach(
        field -> this.maskedFieldsOfTheLine.add(field.simpleFieldReference().fieldId.getText()));
  }

  @Override
  public void enterSimpleFieldReference(final SimpleFieldReferenceContext ctx) {
    final String fieldId = ctx.fieldId.getText();
    if ((this.suppress.isEmpty() || !this.suppress.peek())
        && this.withholdableFields.contains(fieldId)) {
      final Token reference = ctx.getStart();
      this.readValueOf(fieldId, String.format("line %d:%d Field '%s' can be withheld from "
          + "publication, but this line uses its value in an expression, where a viewer cannot "
          + "hide it.", reference.getLine(), reference.getCharPositionInLine(), fieldId));
    }
  }

  @Override
  public void enterVariableReference(final VariableReferenceContext ctx) {
    if (this.suppress.isEmpty() || !this.suppress.peek()) {
      final String variable = ctx.variableName.getText();
      final Token reference = ctx.getStart();
      this.fieldsOfVariables.getOrDefault(variable, Set.of())
          .forEach(fieldId -> this.readValueOf(fieldId, String.format("line %d:%d Variable '$%s' "
              + "holds the value of field '%s', which can be withheld from publication, but this "
              + "line uses it in an expression, where a viewer cannot hide it.",
              reference.getLine(), reference.getCharPositionInLine(), variable, fieldId)));
    }
  }

  /**
   * Reads the value of a field that can be withheld: the variable being declared, if any, holds it;
   * otherwise the line warns when it ends, unless it names the field after MASKED.
   */
  private void readValueOf(final String fieldId, final String warning) {
    if (this.fieldsOfTheDeclaredVariable.isEmpty()) {
      this.warningsOfTheLine.computeIfAbsent(fieldId, field -> new ArrayList<>()).add(warning);
    } else {
      this.fieldsOfTheDeclaredVariable.peek().add(fieldId);
    }
  }

  /**
   * Ends a line, or a global declaration: adds its warnings to the warnings, except those of the
   * fields that it names after MASKED.
   */
  private void endLine() {
    this.warningsOfTheLine.keySet().removeAll(this.maskedFieldsOfTheLine);
    this.warningsOfTheLine.values().forEach(this.warnings::addAll);
    this.warningsOfTheLine.clear();
    this.maskedFieldsOfTheLine.clear();
  }
}
