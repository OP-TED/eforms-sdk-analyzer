package eu.europa.ted.eforms.sdk.analysis.efx;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import eu.europa.ted.efx.model.LineMap;
import eu.europa.ted.efx.sdk2.EfxBaseListener;
import eu.europa.ted.efx.sdk2.EfxErrorReportingLexer;
import eu.europa.ted.efx.sdk2.EfxErrorStrategy;
import eu.europa.ted.efx.sdk2.EfxParser;
import eu.europa.ted.efx.sdk2.EfxParser.BuiltInFunctionExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.BulletedLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.ComputedExpressionBlockContext;
import eu.europa.ted.efx.sdk2.EfxParser.ConditionalExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextBracketContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextIteratorContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextVariableInitializerContext;
import eu.europa.ted.efx.sdk2.EfxParser.CountFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.DictionaryDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.DictionaryKeyClauseContext;
import eu.europa.ted.efx.sdk2.EfxParser.EmptinessConditionContext;
import eu.europa.ted.efx.sdk2.EfxParser.EmptyFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.ExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.FieldFromContextExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.FieldReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.FunctionDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.FunctionInvocationContext;
import eu.europa.ted.efx.sdk2.EfxParser.GlobalDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeaderHeadingTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeaderNormalTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeadingLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.IndexedExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.InvokingLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.LinkedFieldReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.NodeFromContextExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.NormalLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.ParameterDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.PredicateContext;
import eu.europa.ted.efx.sdk2.EfxParser.PredicateOrLookupExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.PreferredLanguageTextExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.PreferredLanguageTextFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.PresenceConditionContext;
import eu.europa.ted.efx.sdk2.EfxParser.RawValueExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.ReferenceExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.SimpleFieldReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.StringFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.TypedVariableInitializerContext;
import eu.europa.ted.efx.sdk2.EfxParser.ValueIteratorContext;
import eu.europa.ted.efx.sdk2.EfxParser.VariableReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenHeadingTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenInvokeTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenNormalTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.WithholdableFieldsContext;

/**
 * Walks an EFX-2 view template and warns where a line uses the value of a field that can be
 * withheld from publication where a viewer cannot hide it.
 *
 * <p>
 * A reference to such a field warns in an expression of a line, for example in
 * {@code ${concat(F, 'x')}}, including what a WHEN, OTHERWISE, {@code WHEN MASKED} or
 * {@code UNLESS MASKED} displays or invokes, unless one of these rules makes it silent:
 * <ul>
 * <li>{@code is present}, {@code is empty}, {@code count} and {@code empty} only ask whether a
 * field is there or how many times, and a field that is withheld is still there;</li>
 * <li>the condition of a WHEN or of an {@code if}, a predicate, the position of an index and the
 * key of a dictionary only choose what a line uses;</li>
 * <li>the field of the context after WITH reaches the screen only through {@code $value} or another
 * reference;</li>
 * <li>a block that displays the value of a field is hidden by the viewer: a field from the context,
 * from the root or from a context variable, with any predicates and indexes, or its raw value, or
 * its text in the preferred language, as {@code ${F[pred]}}, {@code ${F:rawValue}} or
 * {@code ${preferred-language-text(F)}}. {@code ${F}} and {@code ${F|2}} are such blocks too, and
 * never warn: the grammar holds their field as a field identifier, not as a reference;</li>
 * <li>a linked property, as {@code F:publicationDate}, reads another field, which cannot be
 * withheld;</li>
 * <li>a field named after {@code WHEN MASKED} or {@code UNLESS MASKED} is silent anywhere in that
 * line, whatever brackets follow it: the line is trusted to name the occurrences it displays.</li>
 * </ul>
 *
 * <p>
 * A variable, a context variable, a dictionary, a function and the variable of a {@code for},
 * {@code some} or {@code every} give the fields whose value they are declared with, and warn for
 * them where a line uses them, not where they are declared. A parameter of a template or a
 * function gives none, and a context variable before {@code ::} gives an element, not a value.
 */
public class WithholdableFieldListener extends EfxBaseListener {

  private final Set<String> withholdableFields;

  /** Where each line of the text walked was written: in the template, or in a file it includes. */
  private final LineMap lineMap;

  private final List<Warning> warnings = new ArrayList<>();

  /**
   * Whether the warning is suppressed where the walk is: the top of the stack. Each rule that
   * suppresses it, or lifts the suppression again, pushes on enter and pops on exit. The bottom of
   * the stack, outside any such rule, does not suppress it.
   */
  private final Deque<Boolean> suppress = new ArrayDeque<>(List.of(false));

  /** The fields that the line being walked names after MASKED. */
  private final Set<String> maskedFieldsOfTheLine = new HashSet<>();

  /**
   * The warnings of the line being walked, in their order. The line can name fields after MASKED
   * once its WITH part is walked, so its warnings are kept until the line ends.
   */
  private final List<Warning> warningsOfTheLine = new ArrayList<>();

  /**
   * The fields that can be withheld whose value each variable, dictionary or function gives, by its
   * identifier as written: {@code $name} or {@code ?name}.
   */
  private final Map<String, Set<String>> fieldsOfIdentifiers = new HashMap<>();

  /**
   * The fields whose value the variable being declared holds: the top of the stack. A declaration
   * pushes them on enter and pops them on exit. An empty stack is outside any declaration.
   */
  private final Deque<Set<String>> fieldsOfTheDeclaredVariable = new ArrayDeque<>();

  private WithholdableFieldListener(final Set<String> withholdableFields, final LineMap lineMap) {
    this.withholdableFields = withholdableFields;
    this.lineMap = lineMap;
  }

  /**
   * Parses an EFX-2 view template and walks it.
   *
   * @param text the text of the template, with the files it includes
   * @param lineMap where each line of the text was written
   * @param withholdableFields the fields that can be withheld from publication
   * @return the warnings, in the order of the text
   */
  public static List<Warning> warningsOf(final CharStream text, final LineMap lineMap,
      final Set<String> withholdableFields) {
    final EfxParser parser =
        new EfxParser(new CommonTokenStream(new EfxErrorReportingLexer(text)));
    parser.setErrorHandler(new EfxErrorStrategy());
    final WithholdableFieldListener listener =
        new WithholdableFieldListener(withholdableFields, lineMap);
    ParseTreeWalker.DEFAULT.walk(listener, parser.templateFile());
    return listener.warnings;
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

  /**
   * Suppresses the warning in an expression that only chooses what its rule gives, which has no rule
   * of its own in the grammar: the condition of a WHEN or of an {@code if}, and the position of an
   * index. The test of a {@code some} or {@code every} is not one: its truth is the value.
   */
  @Override
  public void enterEveryRule(final ParserRuleContext ctx) {
    if (onlyChooses(ctx)) {
      this.suppress.push(true);
    }
  }

  @Override
  public void exitEveryRule(final ParserRuleContext ctx) {
    if (onlyChooses(ctx)) {
      this.suppress.pop();
    }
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
    this.suppress.push(isValueOfAField(ctx.expression()));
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
    this.declare("$" + ctx.variableName.getText());
  }

  @Override
  public void exitTypedVariableInitializer(final TypedVariableInitializerContext ctx) {
    this.fieldsOfTheDeclaredVariable.pop();
  }

  @Override
  public void enterValueIterator(final ValueIteratorContext ctx) {
    this.declare("$" + ctx.variableName.getText());
  }

  @Override
  public void exitValueIterator(final ValueIteratorContext ctx) {
    this.fieldsOfTheDeclaredVariable.pop();
  }

  @Override
  public void enterContextIterator(final ContextIteratorContext ctx) {
    this.declare("$" + ctx.variableName.getText());
  }

  @Override
  public void exitContextIterator(final ContextIteratorContext ctx) {
    this.fieldsOfTheDeclaredVariable.pop();
  }

  /**
   * A context variable holds the field it is declared with, which reaches the screen where a line
   * displays the variable: its field is read, unlike the field of a context.
   */
  @Override
  public void enterContextVariableInitializer(final ContextVariableInitializerContext ctx) {
    this.declare("$" + ctx.variableName.getText());
    this.suppress.push(false);
  }

  @Override
  public void exitContextVariableInitializer(final ContextVariableInitializerContext ctx) {
    this.suppress.pop();
    this.fieldsOfTheDeclaredVariable.pop();
  }

  /**
   * A dictionary holds the field it indexes, which reaches the screen where a line looks it up.
   */
  @Override
  public void enterDictionaryDeclaration(final DictionaryDeclarationContext ctx) {
    this.declare("$" + ctx.dictionaryName.getText());
  }

  @Override
  public void exitDictionaryDeclaration(final DictionaryDeclarationContext ctx) {
    this.fieldsOfTheDeclaredVariable.pop();
  }

  /**
   * The key of a dictionary, like a predicate, only chooses what a lookup gives: it is suppressed.
   */
  @Override
  public void enterDictionaryKeyClause(final DictionaryKeyClauseContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitDictionaryKeyClause(final DictionaryKeyClauseContext ctx) {
    this.suppress.pop();
  }

  /**
   * A function gives the fields whose value its expression is computed from, which reach the
   * screen where a line calls it.
   */
  @Override
  public void enterFunctionDeclaration(final FunctionDeclarationContext ctx) {
    this.declare("?" + ctx.functionName.getText());
  }

  @Override
  public void exitFunctionDeclaration(final FunctionDeclarationContext ctx) {
    this.fieldsOfTheDeclaredVariable.pop();
  }

  /**
   * A parameter of a template or a function holds whatever the line that invokes it passes, which
   * the listener does not follow: it holds no field.
   */
  @Override
  public void enterParameterDeclaration(final ParameterDeclarationContext ctx) {
    this.fieldsOfIdentifiers.put("$" + ctx.parameterName.getText(), new HashSet<>());
  }

  @Override
  public void enterWithholdableFields(final WithholdableFieldsContext ctx) {
    ctx.withholdableField().forEach(
        field -> this.maskedFieldsOfTheLine.add(field.simpleFieldReference().fieldId.getText()));
  }

  @Override
  public void enterSimpleFieldReference(final SimpleFieldReferenceContext ctx) {
    final String fieldId = ctx.fieldId.getText();
    // A linked property, as F:publicationDate, reads another field, which cannot be withheld.
    final boolean readsAnotherField = ctx.getParent() instanceof LinkedFieldReferenceContext
        && ((LinkedFieldReferenceContext) ctx.getParent()).linkedFieldProperty() != null;
    if (!this.suppress.peek() && !readsAnotherField
        && this.withholdableFields.contains(fieldId)) {
      this.readValueOf(new Warning(this.positionOf(ctx.getStart()), fieldId, null));
    }
  }

  @Override
  public void enterVariableReference(final VariableReferenceContext ctx) {
    // A context variable before ::, as $c::F, gives the element F is read from, not its value.
    final boolean givesAContext = ctx.getParent() instanceof FieldFromContextExpressionContext
        || ctx.getParent() instanceof NodeFromContextExpressionContext;
    if (!givesAContext) {
      this.readValuesOf("$" + ctx.variableName.getText(), ctx.getStart());
    }
  }

  @Override
  public void enterFunctionInvocation(final FunctionInvocationContext ctx) {
    this.readValuesOf("?" + ctx.functionName.getText(), ctx.getStart());
  }

  /**
   * Reads the values that a variable, a dictionary or a function gives, unless the warning is
   * suppressed: the value of each field that can be withheld that it holds.
   */
  private void readValuesOf(final String identifier, final Token reference) {
    if (!this.suppress.peek()) {
      this.fieldsOfIdentifiers.getOrDefault(identifier, Set.of())
          .forEach(fieldId -> this.readValueOf(
              new Warning(this.positionOf(reference), fieldId, identifier)));
    }
  }

  /**
   * @return where a token was written, as "line 3:12", followed by " in 'file'" when it is in an
   *         included file
   */
  private String positionOf(final Token token) {
    return this.lineMap.positionOf(token.getLine(), token.getCharPositionInLine());
  }

  /**
   * Declares a variable, a dictionary or a function, whose value is read until the declaration
   * ends: it holds the fields read meanwhile, in place of those of any earlier one of the same
   * identifier.
   */
  private void declare(final String identifier) {
    final Set<String> fields = new HashSet<>();
    this.fieldsOfIdentifiers.put(identifier, fields);
    this.fieldsOfTheDeclaredVariable.push(fields);
  }

  /**
   * Whether a rule is an expression that only chooses what its parent gives: the condition of a
   * WHEN or of an {@code if}, or the position of an index.
   */
  private static boolean onlyChooses(final ParserRuleContext ctx) {
    final ParserRuleContext parent = ctx.getParent();
    return parent instanceof WhenNormalTemplateContext
        && ctx == ((WhenNormalTemplateContext) parent).expression()
        || parent instanceof WhenHeadingTemplateContext
            && ctx == ((WhenHeadingTemplateContext) parent).expression()
        || parent instanceof WhenInvokeTemplateContext
            && ctx == ((WhenInvokeTemplateContext) parent).expression()
        || parent instanceof ConditionalExpressionContext
            && ctx == ((ConditionalExpressionContext) parent).expression(0)
        || parent instanceof IndexedExpressionContext
            && ctx == ((IndexedExpressionContext) parent).expression(1)
        || parent instanceof ContextBracketContext
            && ctx == ((ContextBracketContext) parent).position;
  }

  /**
   * Whether an expression is the value of a field as the viewer displays it, hiding it if it is
   * withheld. It follows the toolkit, where {@code Origin.privacy()} gives the privacy of the field
   * only through its overrides in {@code FieldOrigin} (the field itself), {@code RawValueOrigin}
   * (its raw value) and {@code PreferredLanguageTextOrigin} (its text in the preferred language).
   */
  private static boolean isValueOfAField(final ExpressionContext expression) {
    if (expression instanceof RawValueExpressionContext) {
      return isField(((RawValueExpressionContext) expression).expression());
    }
    if (expression instanceof PreferredLanguageTextExpressionContext) {
      return isField(((PreferredLanguageTextExpressionContext) expression).expression());
    }
    if (expression instanceof BuiltInFunctionExpressionContext) {
      final StringFunctionContext function =
          ((BuiltInFunctionExpressionContext) expression).builtInFunction().stringFunction();
      return function instanceof PreferredLanguageTextFunctionContext
          && isField(((PreferredLanguageTextFunctionContext) function).expression());
    }
    return isField(expression);
  }

  /**
   * Whether an expression is a field: a reference to it, from the context, from the root or from a
   * context variable, followed by any predicates and indexes, which keep the field's occurrences,
   * as the toolkit's {@code FieldOrigin} keeps them through {@code filteredBy} and
   * {@code indexedBy}.
   */
  private static boolean isField(final ExpressionContext expression) {
    if (expression instanceof PredicateOrLookupExpressionContext) {
      return isField(((PredicateOrLookupExpressionContext) expression).expression());
    }
    if (expression instanceof IndexedExpressionContext) {
      return isField(((IndexedExpressionContext) expression).expression(0));
    }
    if (expression instanceof FieldFromContextExpressionContext) {
      return ((FieldFromContextExpressionContext) expression).linkedFieldReference()
          .linkedFieldProperty() == null;
    }
    if (expression instanceof ReferenceExpressionContext) {
      final FieldReferenceContext field =
          ((ReferenceExpressionContext) expression).reference().fieldReference();
      if (field == null) {
        return false;
      }
      final LinkedFieldReferenceContext linked = field.absoluteFieldReference() != null
          ? field.absoluteFieldReference().linkedFieldReference()
          : field.linkedFieldReference();
      return linked.linkedFieldProperty() == null;
    }
    return false;
  }

  /**
   * Reads the value of a field that can be withheld: the variable being declared, if any, holds it;
   * otherwise the line warns when it ends, unless it names the field after MASKED.
   */
  private void readValueOf(final Warning warning) {
    if (this.fieldsOfTheDeclaredVariable.isEmpty()) {
      this.warningsOfTheLine.add(warning);
    } else {
      this.fieldsOfTheDeclaredVariable.peek().add(warning.getFieldId());
    }
  }

  /**
   * Ends a line, or a global declaration: adds its warnings to the warnings, except those of the
   * fields that it names after MASKED.
   */
  private void endLine() {
    this.warningsOfTheLine.stream()
        .filter(warning -> !this.maskedFieldsOfTheLine.contains(warning.getFieldId()))
        .forEach(this.warnings::add);
    this.warningsOfTheLine.clear();
    this.maskedFieldsOfTheLine.clear();
  }

  /**
   * A field that can be withheld from publication whose value a line uses where a viewer cannot
   * hide it, read directly or through a variable, a dictionary or a function.
   */
  public static final class Warning {

    private final String position;
    private final String fieldId;
    private final String identifier;

    Warning(final String position, final String fieldId, final String identifier) {
      this.position = position;
      this.fieldId = fieldId;
      this.identifier = identifier;
    }

    /**
     * @return where the value is used, as "line 3:12", followed by " in 'file'" when it is in an
     *         included file
     */
    public String getPosition() {
      return this.position;
    }

    public String getFieldId() {
      return this.fieldId;
    }

    /**
     * @return the variable, dictionary or function through which the value is used, as written:
     *         {@code $name} or {@code ?name}; empty when the field is read directly
     */
    public Optional<String> getIdentifier() {
      return Optional.ofNullable(this.identifier);
    }

    /**
     * @return the warning as the analyser reports it
     */
    public String getMessage() {
      return String.format("%s Field '%s' can be withheld from publication, but this line uses "
          + "its value%s in an expression, where a viewer cannot hide it.", this.position,
          this.fieldId, this.identifier == null ? "" : " through '" + this.identifier + "'");
    }
  }
}
