package eu.europa.ted.eforms.sdk.analysis.fact;

import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import eu.europa.ted.eforms.sdk.analysis.domain.field.CodeListProperty;
import eu.europa.ted.eforms.sdk.analysis.domain.field.CodeListPropertyValue;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdField;
import eu.europa.ted.eforms.sdk.analysis.domain.field.fwd.FwdNode;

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

  public String getCalculatedValue() {
    return this.field.getCalculatedValue();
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
