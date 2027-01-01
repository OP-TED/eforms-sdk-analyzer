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
import java.util.TreeMap;
import java.util.function.Predicate;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import eu.europa.ted.efx.exceptions.SymbolResolutionException;
import eu.europa.ted.efx.interfaces.SymbolResolver;
import eu.europa.ted.efx.interfaces.SymbolResolver.DataElement;
import eu.europa.ted.efx.model.CombinedText;
import eu.europa.ted.efx.model.Context;
import eu.europa.ted.efx.model.LineMap;
import eu.europa.ted.efx.parser.EfxErrorReportingLexer;
import eu.europa.ted.efx.parser.EfxErrorStrategy;
import eu.europa.ted.efx.references.EfxReferenceResolver;
import eu.europa.ted.efx.references.EfxReferenceResolver.Binding;
import eu.europa.ted.efx.sdk2.EfxBaseListener;
import eu.europa.ted.efx.sdk2.EfxParser;
import eu.europa.ted.efx.sdk2.EfxParser.AttributeReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.BuiltInFunctionInvocationExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.BulletedLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.ConditionalExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextDeclarationBlockContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextIteratorContext;
import eu.europa.ted.efx.sdk2.EfxParser.ContextVariableInitializerContext;
import eu.europa.ted.efx.sdk2.EfxParser.CountFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.DeclaredFunctionInvocationContext;
import eu.europa.ted.efx.sdk2.EfxParser.DictionaryDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.DictionaryKeyClauseContext;
import eu.europa.ted.efx.sdk2.EfxParser.EmptinessConditionContext;
import eu.europa.ted.efx.sdk2.EfxParser.EmptyFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.ExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.FormattedValueExpressionBlockContext;
import eu.europa.ted.efx.sdk2.EfxParser.FunctionDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.GlobalDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeaderHeadingTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeaderNormalTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeaderSectionLinesContext;
import eu.europa.ted.efx.sdk2.EfxParser.HeadingLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.IndentationContext;
import eu.europa.ted.efx.sdk2.EfxParser.IndexerContext;
import eu.europa.ted.efx.sdk2.EfxParser.InstanceFieldPropertyExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.InvokingLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.KeyLookupContext;
import eu.europa.ted.efx.sdk2.EfxParser.LinkedFieldReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.MaskedFieldsContext;
import eu.europa.ted.efx.sdk2.EfxParser.NormalLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.ParameterDeclarationContext;
import eu.europa.ted.efx.sdk2.EfxParser.PredicateFilterContext;
import eu.europa.ted.efx.sdk2.EfxParser.PreferredLanguageTextFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.PresenceConditionContext;
import eu.europa.ted.efx.sdk2.EfxParser.QualifiedExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.QualifiedReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.ReferenceExpressionContext;
import eu.europa.ted.efx.sdk2.EfxParser.ReferenceInFieldNotationContext;
import eu.europa.ted.efx.sdk2.EfxParser.ReferenceInEntityNotationContext;
import eu.europa.ted.efx.sdk2.EfxParser.StringFunctionContext;
import eu.europa.ted.efx.sdk2.EfxParser.TemplateLineContext;
import eu.europa.ted.efx.sdk2.EfxParser.TypedVariableInitializerContext;
import eu.europa.ted.efx.sdk2.EfxParser.UnqualifiedReferenceInEntityNotationContext;
import eu.europa.ted.efx.sdk2.EfxParser.ValueIteratorContext;
import eu.europa.ted.efx.sdk2.EfxParser.VariableReferenceContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenHeadingTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenInvokeTemplateContext;
import eu.europa.ted.efx.sdk2.EfxParser.WhenNormalTemplateContext;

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
 * never warn. The toolkit resolves each reference to the same field in either notation.</li>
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

  private final Predicate<String> canBeWithheld;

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

  private final SymbolResolver symbols;
  private final EfxReferenceResolver references;
  private final TreeMap<Integer, Binding> lines = new TreeMap<>();
  private final Map<String, Binding> contexts = new HashMap<>();
  private int indent;

  private WithholdableFieldListener(final Predicate<String> canBeWithheld, final LineMap lineMap,
      final SymbolResolver symbols) {
    this.canBeWithheld = canBeWithheld;
    this.lineMap = lineMap;
    this.symbols = symbols;
    this.references = new EfxReferenceResolver(symbols, this::enclosing);
  }

  private Binding enclosing(final ParserRuleContext use, final String variable) {
    if (variable != null) {
      return this.contexts.get(variable);
    }
    return this.lines.isEmpty() ? this.references.notice() : this.lines.lastEntry().getValue();
  }

  /**
   * Checks an EFX 2 template using only the supplied field IDs. Use this overload for
   * field notation that needs no metadata lookup. For entity notation, navigation or
   * attribute lookups, use {@link #warningsOf(CombinedText, SymbolResolver)}.
   *
   * @param text the text of the template, with the files it includes
   * @param lineMap where each line of the text was written
   * @param withholdableFields the fields that can be withheld from publication
   * @return the warnings, in the order of the text
   */
  public static List<Warning> warningsOf(final CharStream text, final LineMap lineMap,
      final Set<String> withholdableFields) {
    return warningsOf(text, lineMap, withholdableFields::contains, null);
  }

  /** Checks both field and entity notation using the same symbol resolver as the translator. */
  public static List<Warning> warningsOf(final CombinedText text, final SymbolResolver symbols) {
    return warningsOf(text, text.getLineMap(), id -> {
      final String code = symbols.getPrivacyCodeOfField(id);
      return code != null && !code.isEmpty();
    }, symbols);
  }

  static List<Warning> warningsOf(final CharStream text, final LineMap lineMap,
      final Predicate<String> canBeWithheld, final SymbolResolver symbols) {
    final EfxParser parser =
        new EfxParser(new CommonTokenStream(new EfxErrorReportingLexer(text)));
    parser.setErrorHandler(new EfxErrorStrategy());
    final WithholdableFieldListener listener =
        new WithholdableFieldListener(canBeWithheld, lineMap, symbols);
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
    if (this.symbols != null && (ctx.getParent() instanceof TemplateLineContext
        || ctx.getParent() instanceof HeaderSectionLinesContext)) {
      // The translator has already checked indentation. A WITH reads from the enclosing line.
      final IndentationContext indentation = ctx.getRuleContext(IndentationContext.class, 0);
      this.indent = indentation == null ? 0 : indentation.getText().length();
      this.lines.tailMap(this.indent).clear();
      if (ctx.getRuleContext(ContextDeclarationBlockContext.class, 0) == null) {
        this.lines.put(this.indent, this.references.notice());
      }
    }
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
    var initializer = ctx.contextVariableInitializer();
    this.suppress.pop();
    if (this.symbols == null && initializer == null) {
      return;
    }
    var selected = this.selection(initializer == null ? ctx.qualifiedReference() : initializer.qualifiedReference());
    if (selected == null) {
      return;
    }
    final Binding line = new Binding(selected, ctx.start);
    this.lines.put(this.indent, line);
    if (initializer != null) {
      this.contexts.put(initializer.variableName.getText(), line);
    }
  }

  @Override
  public void enterFormattedValueExpressionBlock(final FormattedValueExpressionBlockContext ctx) {
    this.suppress.push(isValueOfAField(ctx.expression()));
  }

  @Override
  public void exitFormattedValueExpressionBlock(final FormattedValueExpressionBlockContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterPredicateFilter(final PredicateFilterContext ctx) {
    this.suppress.push(true);
  }

  @Override
  public void exitPredicateFilter(final PredicateFilterContext ctx) {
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
    if (this.symbols != null) {
      this.contexts.put(ctx.variableName.getText(), new Binding(this.references.endpoint(ctx), ctx.start));
    }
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
  public void enterMaskedFields(final MaskedFieldsContext ctx) {
    for (var field : ctx.qualifiedReference()) {
      var selected = this.selection(field);
      if (selected != null) {
        this.maskedFieldsOfTheLine.add(selected.symbol());
      }
    }
  }

  // A bound attribute is a field in its own right. Only read the base field if the
  // attribute has no SDK field, in which case a viewer cannot mask it independently.
  private void enterAttribute(final ParserRuleContext ctx, final Context field) {
    if (field != null) {
      this.readField(field.symbol(), ctx.start);
    }
    this.suppress.push(this.suppress.peek() || field != null);
  }

  @Override
  public void enterAttributeReference(final AttributeReferenceContext ctx) {
    this.enterAttribute(ctx, this.symbols == null || this.suppress.peek() ? null : this.references.attributeField(ctx));
  }

  @Override
  public void exitAttributeReference(final AttributeReferenceContext ctx) {
    this.suppress.pop();
  }

  @Override
  public void enterLinkedFieldReference(final LinkedFieldReferenceContext ctx) {
    // A linked property reads a separate field that cannot itself be withheld.
    this.suppress.push(true);
  }

  @Override
  public void exitLinkedFieldReference(final LinkedFieldReferenceContext ctx) {
    this.suppress.pop();
  }

  private static Token target(final ReferenceInFieldNotationContext ctx) {
    return ctx.navigation() == null ? ctx.id : ctx.navigation().target;
  }

  private String fieldId(final Token token) {
    if (this.symbols == null) {
      // The set-only overload recognises only the fields supplied by the caller.
      String id = EfxReferenceResolver.dataElementId(token);
      return this.canBeWithheld.test(id) ? id : null;
    }
    var element = this.references.identifier(token);
    return element.kind() == DataElement.Kind.FIELD ? element.id() : null;
  }

  private Context selection(final QualifiedReferenceContext field) {
    if (this.symbols != null) {
      return this.references.endpoint(field);
    }
    var base = field.reference().baseReference();
    if (base == null) {
      return null;
    }
    if (base.variableReference() != null) {
      var variable = this.contexts.get(base.variableReference().variableName.getText());
      return variable == null ? null : variable.selection();
    }
    if (base.referenceInFieldNotation() == null) {
      throw SymbolResolutionException.businessEntitiesUnavailable();
    }
    String id = this.fieldId(target(base.referenceInFieldNotation()));
    return id == null ? null : Context.of(List.of(DataElement.field(id)), null);
  }

  @Override
  public void enterReferenceInFieldNotation(final ReferenceInFieldNotationContext ctx) {
    if (!this.suppress.peek()) {
      var token = target(ctx);
      String id = this.fieldId(token);
      if (id != null) {
        this.readField(id, token);
      }
    }
  }

  @Override
  public void enterReferenceInEntityNotation(final ReferenceInEntityNotationContext ctx) {
    if (!this.suppress.peek()) {
      final Context selected = this.references.endpoint(ctx);
      if (selected.isFieldContext()) {
        this.readField(selected.symbol(), ctx.start);
      }
    }
  }

  private void readField(final String fieldId, final Token token) {
    if (!this.suppress.peek() && this.canBeWithheld.test(fieldId)) {
      this.readValueOf(new Warning(this.positionOf(token), fieldId, null));
    }
  }

  @Override
  public void enterVariableReference(final VariableReferenceContext ctx) {
    // A context variable before ::, as $c::F, gives the element F is read from, not its value.
    final boolean givesAContext = ctx.getParent() instanceof ReferenceInFieldNotationContext
        || ctx.getParent() instanceof UnqualifiedReferenceInEntityNotationContext;
    if (!givesAContext) {
      this.readValuesOf("$" + ctx.variableName.getText(), ctx.getStart());
    }
  }

  @Override
  public void enterDeclaredFunctionInvocation(final DeclaredFunctionInvocationContext ctx) {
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
    if (identifier.startsWith("$")) {
      this.contexts.remove(identifier.substring(1));
    }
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
    if (ctx instanceof QualifiedReferenceContext) {
      if (parent instanceof InstanceFieldPropertyExpressionContext) {
        var property = ((InstanceFieldPropertyExpressionContext) parent).instanceFieldProperty();
        return property.WasWithheld() != null || property.IsWithheld() != null
            || property.IsMasked() != null || property.IsDisclosed() != null;
      }
      // INDEX and context variables can supply displayed values.
      return parent instanceof MaskedFieldsContext || parent instanceof EfxParser.ShorthandIndirectLabelIdContext;
    }
    return parent instanceof WhenNormalTemplateContext
            && ctx == ((WhenNormalTemplateContext) parent).expression()
        || parent instanceof WhenHeadingTemplateContext
            && ctx == ((WhenHeadingTemplateContext) parent).expression()
        || parent instanceof WhenInvokeTemplateContext
            && ctx == ((WhenInvokeTemplateContext) parent).expression()
        || parent instanceof ConditionalExpressionContext
            && ctx == ((ConditionalExpressionContext) parent).expression(0)
        || parent instanceof IndexerContext
        || parent instanceof KeyLookupContext;
  }

  /**
   * Whether an expression is the value of a field as the viewer displays it, hiding it if it is
   * withheld. It follows the toolkit, where {@code Origin.privacy()} gives the privacy of the field
   * only through its overrides in {@code FieldOrigin} (the field itself), {@code RawValueOrigin}
   * (its raw value) and {@code PreferredLanguageTextOrigin} (its text in the preferred language).
   */
  private boolean isValueOfAField(final ExpressionContext expression) {
    if (expression instanceof InstanceFieldPropertyExpressionContext) {
      var read = (InstanceFieldPropertyExpressionContext) expression;
      var property = read.instanceFieldProperty();
      if (property.RawValue() == null && property.PreferredLanguageText() == null) {
        return false;
      }
      var attribute = read.qualifiedReference().reference().attributeReference();
      return attribute == null || this.symbols != null && this.references.attributeField(attribute) != null;
    }
    if (expression instanceof BuiltInFunctionInvocationExpressionContext) {
      final StringFunctionContext function =
          ((BuiltInFunctionInvocationExpressionContext) expression).builtInFunctionInvocation().stringFunction();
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
  private boolean isField(final ExpressionContext expression) {
    if (expression instanceof QualifiedExpressionContext) {
      var qualified = (QualifiedExpressionContext) expression;
      var qualifier = qualified.qualifier();
      return (qualifier.indexer() != null || qualifier.filter() instanceof PredicateFilterContext)
          && this.isField(qualified.expression());
    }
    if (expression instanceof ReferenceExpressionContext) {
      final EfxParser.ReferenceContext reference = ((ReferenceExpressionContext) expression).reference();
      if (reference.attributeReference() != null) {
        return this.symbols != null && this.references.attributeField(reference.attributeReference()) != null;
      }
      var base = reference.baseReference();
      if (base == null || base.referenceInEntityNotation() != null) {
        return true;
      }
      if (base.variableReference() != null) {
        var variable = this.contexts.get(base.variableReference().variableName.getText());
        return variable != null && variable.selection().isFieldContext();
      }
      return this.fieldId(target(base.referenceInFieldNotation())) != null;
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
