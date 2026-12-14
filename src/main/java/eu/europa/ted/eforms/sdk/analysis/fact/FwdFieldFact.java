package eu.europa.ted.eforms.sdk.analysis.fact;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import eu.europa.ted.eforms.sdk.analysis.domain.field.AbstractConstraint;
import eu.europa.ted.eforms.sdk.analysis.domain.field.AbstractFieldProperty;
import eu.europa.ted.eforms.sdk.analysis.domain.field.BooleanConstraint;
import eu.europa.ted.eforms.sdk.analysis.domain.field.CodeListProperty;
import eu.europa.ted.eforms.sdk.analysis.domain.field.CodeListPropertyValue;
import eu.europa.ted.eforms.sdk.analysis.domain.field.XmlElementPosition;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdField;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdNode;
import eu.europa.ted.eforms.sdk.analysis.util.XPathUtils;
import eu.europa.ted.eforms.xpath.XPathInfo;
import eu.europa.ted.eforms.xpath.XPathProcessor;

/**
 * Fact over a field of {@code fields/fwd/fields.json} (TEDEFO-5457). Deliberately duplicates the
 * small set of {@code listName}-attribute helper methods also found on {@link FieldFact}
 * ({@code isListNameAttributeField}, {@code getEffectiveListNames}, {@code
 * calculatedValueMatches}) rather than sharing them: the two facts wrap two independently evolving
 * domain classes ({@link FwdField} vs. {@code Field}), and {@code fields/fwd/fields.json} has no
 * {@code presetValue} to mirror {@code FieldFact.presetValueMatches}, so a shared base would have
 * to either expose a method that never applies here or be split later anyway.
 */
public class FwdFieldFact implements SdkComponentFact<String> {
  private static final long serialVersionUID = 1L;

  private final FwdField field;

  private int stepCount = 0;

  public FwdFieldFact(final FwdField field) {
    this.field = field;
  }

  public String getParentNodeId() {
    return this.field.getParentNodeId();
  }

  public FwdNode getParent() {
    return this.field.getParentNode();
  }

  public String getXpathAbsolute() {
    return this.field.getXpathAbsolute();
  }

  public String getXpathRelative() {
    return this.field.getXpathRelative();
  }

  public String getType() {
    return this.field.getType();
  }

  public String getAttributeOf() {
    return this.field.getAttributeOf();
  }

  public String getAttributeName() {
    return this.field.getAttributeName();
  }

  public List<String> getAttributes() {
    return this.field.getAttributes();
  }

  public String getIdentifiedBusinessEntityId() {
    return this.field.getIdentifiedBusinessEntityId();
  }

  /**
   * Mirrors {@code FieldFact.getCodelistId}, but — unlike it — tolerates a {@code codelist}
   * property with no {@code value} (e.g. {@code "codelist": {}"}) rather than throwing
   * (TEDEFO-5441). Not a shape the current mdm-lib exporter produces (SDK1's {@code
   * FieldCodelists.handle()} always builds a concrete value before ever setting the property, and
   * {@code FieldV2} only maps an already-non-null SDK1 value through) — this is defensive, for SDK
   * folders not produced by that exact path: hand-edited content, a future exporter regression, or
   * mdm-lib's separate {@code analyse emd} path, which was not checked for the same guarantee. A
   * null-guard here means such a field surfaces as a normal "missing codelist" finding instead of
   * crashing the whole validation run.
   */
  public String getCodelistId() {
    if (this.field.getCodelist() == null) {
      return null;
    }
    final CodeListPropertyValue value = this.field.getCodelist().getValue();
    return value == null ? null : value.getId();
  }

  public String getCalculatedValue() {
    return this.field.getCalculatedValue();
  }

  public List<XmlElementPosition> getXsdSequenceOrder() {
    return this.field.getXsdSequenceOrder();
  }

  public int getXsdSequenceOrderCount() {
    return getXsdSequenceOrder() == null ? 0 : getXsdSequenceOrder().size();
  }

  /**
   * True if the last step of the relative path corresponds to an XML attribute. Mirrors {@code
   * FieldFact.isAttribute}, but — unlike it — tolerates a null relative XPath (returning {@code
   * false}) rather than throwing: a minimal test fixture for one fwd rule has no reason to fill in
   * every field's xpathRelative just so unrelated rules over the same fwdFields data store (e.g.
   * "Fields corresponding to XML attributes...") don't crash the whole validation run instead of
   * simply not matching (TEDEFO-5441).
   */
  public boolean isAttribute() {
    return getXpathRelative() != null && XPathProcessor.parse(getXpathRelative()).isAttribute();
  }

  /** Mirrors {@code FieldFact.getXpathRelativeElementCount}. */
  public int getXpathRelativeElementCount() {
    if (this.stepCount == 0 && getXpathRelative() != null) {
      final XPathInfo xpathInfo = XPathProcessor.parse(getXpathRelative());
      this.stepCount = xpathInfo.getSteps().size();
      if (xpathInfo.isAttribute()) {
        // we don't want to count attributes
        this.stepCount--;
      }
    }
    return this.stepCount;
  }

  /**
   * Mirrors {@code FieldFact.getInvalidXpathRelativeSteps}, tolerating a null relative XPath the
   * same way {@link #isAttribute()} does (TEDEFO-5441).
   */
  public List<String> getInvalidXpathRelativeSteps() {
    if (getXpathRelative() == null) {
      return List.of();
    }
    return XPathProcessor.parse(getXpathRelative()).getSteps().stream()
        .map(s -> s.getStepText())
        .filter(x -> XPathUtils.isAscendingStep(x))
        .collect(Collectors.toList());
  }

  /**
   * The dynamic properties of the field that carry notice-type/label information. Unlike {@code
   * FieldFact.getDynamicProperties}, this omits {@code repeatable} (a plain boolean here, not a
   * {@code BooleanProperty} with constraints) and {@code inChangeNotice}/{@code
   * inContinueProcedure} (not present on {@link FwdField} at all).
   */
  private Stream<AbstractFieldProperty<? extends AbstractConstraint<?>, ?>> getDynamicProperties() {
    return Stream.of(this.field.getForbidden(), this.field.getMandatory(),
        this.field.getCodelist(), this.field.getPattern(), this.field.getNumericRange(),
        this.field.getAssertion());
  }

  /**
   * Same exclusion of the assertion property as {@code FieldFact.getSingleValuedDynamicProperties}
   * (a field regularly has several assertions for the same notice subtype on purpose).
   */
  private Stream<AbstractFieldProperty<? extends AbstractConstraint<?>, ?>> getSingleValuedDynamicProperties() {
    return Stream.of(this.field.getForbidden(), this.field.getMandatory(),
        this.field.getCodelist(), this.field.getPattern(), this.field.getNumericRange());
  }

  /** Mirrors {@code FieldFact.getAllNoticeTypes}. */
  public Set<String> getAllNoticeTypes() {
    final Set<String> noticeTypes = new HashSet<>();
    getDynamicProperties().forEach(property -> {
      if (property != null) {
        noticeTypes.addAll(property.getAllNoticeTypeIds());
      }
    });
    return noticeTypes;
  }

  /** Mirrors {@code FieldFact.getDuplicateNoticeTypes}. */
  public Set<String> getDuplicateNoticeTypes() {
    final Set<String> noticeTypes = new HashSet<>();
    getSingleValuedDynamicProperties().forEach(property -> {
      if (property != null) {
        noticeTypes.addAll(property.getDuplicateNoticeTypeIds());
      }
    });
    return noticeTypes;
  }

  /** Mirrors {@code FieldFact.getAllLabelIds}. */
  public Set<String> getAllLabelIds() {
    final Set<String> labelIds = new HashSet<>();
    getDynamicProperties().forEach(property -> {
      if (property != null) {
        labelIds.add(property.getMessage());
        labelIds.addAll(property.getAllConstraintsLabelIds());
      }
    });
    return labelIds;
  }

  /** Mirrors {@code FieldFact.getAlwaysMandatoryConstraint}. */
  public BooleanConstraint getAlwaysMandatoryConstraint() {
    if (this.field.getMandatory() == null) {
      return null;
    }

    final List<BooleanConstraint> constraints = this.field.getMandatory().getConstraints();
    if (constraints == null) {
      return null;
    }

    final BooleanConstraint mandatory = constraints.stream()
        .filter((BooleanConstraint constraint) -> StringUtils.isBlank(constraint.getCondition()))
        .findFirst()
        .orElse(null);

    if (mandatory != null && this.field.getForbidden() != null) {
      mandatory.getNoticeTypes().removeAll(this.field.getForbidden().getAllNoticeTypeIds());
    }

    return mandatory;
  }

  /**
   * True for a "-List" attribute field: the {@code listName} attribute of a code element, whose
   * value is derived from the codelist. Mirrors {@code FieldFact.isListNameAttributeField}.
   */
  public boolean isListNameAttributeField() {
    return "listName".equals(this.field.getAttributeName()) && this.field.getAttributeOf() != null
        && this.field.getId() != null && this.field.getId().endsWith("-List");
  }

  /**
   * The listNames the element must have according to its codelist property. Mirrors {@code
   * FieldFact.getEffectiveListNames}.
   */
  public Set<String> getEffectiveListNames() {
    final Set<String> listNames = new TreeSet<>();
    final CodeListProperty codeList = this.field.getCodelist();
    if (codeList == null) {
      return listNames;
    }
    addEffectiveListName(listNames, codeList.getValue());
    codeList.getConstraints().forEach(c -> addEffectiveListName(listNames, c.getValue()));
    return listNames;
  }

  private static void addEffectiveListName(final Set<String> listNames,
      final CodeListPropertyValue value) {
    if (value == null) {
      return;
    }
    final String listName = StringUtils.firstNonBlank(value.getListName(), value.getParentId(),
        value.getId());
    if (listName != null) {
      listNames.add(listName);
    }
  }

  /**
   * True if the calculated value is present and computes every one of the expected listNames,
   * i.e. is of the form {@code WITH ND-Root COMPUTE 'listName'}. Mirrors {@code
   * FieldFact.calculatedValueMatches}.
   */
  public boolean calculatedValueMatches(final Set<String> expectedListNames) {
    final String efx = this.field.getCalculatedValue();
    return !StringUtils.isBlank(efx) && expectedListNames.stream().allMatch(
        n -> Pattern.compile("\\bCOMPUTE\\s+['\"]" + Pattern.quote(n) + "['\"]\\s*$")
            .matcher(efx.trim()).find());
  }

  @Override
  public String getId() {
    return this.field.getId();
  }

  @Override
  public String getTypeName() {
    return "fwdField";
  }
}
