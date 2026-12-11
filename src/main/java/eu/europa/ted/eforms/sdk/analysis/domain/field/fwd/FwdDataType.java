package eu.europa.ted.eforms.sdk.analysis.domain.field.fwd;

import java.io.Serializable;
import java.util.List;

/**
 * A data type of {@code fields/fwd/data-types.json} (TEDEFO-5457): the catalogue of value kinds
 * ({@code amount}, {@code code}, {@code currency}, ...) that a {@link FwdField#getType()} refers
 * to, each with its masking value, display types and (for types that carry one, e.g. {@code
 * amount}'s {@code currencyID}) its attribute.
 */
public class FwdDataType implements Serializable {
  private static final long serialVersionUID = 1L;

  private String type;
  private String description;
  private String valueType;
  private String maskingValue;
  private List<String> displayTypes;

  /** Present on data types whose value has a listName, e.g. {@code currency}. */
  private String listName;

  /** Present on data types that carry an XML attribute, e.g. {@code amount}'s {@code currencyID}. */
  private DataTypeAttribute attribute;

  public String getType() {
    return this.type;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public String getDescription() {
    return this.description;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  public String getValueType() {
    return this.valueType;
  }

  public void setValueType(final String valueType) {
    this.valueType = valueType;
  }

  public String getMaskingValue() {
    return this.maskingValue;
  }

  public void setMaskingValue(final String maskingValue) {
    this.maskingValue = maskingValue;
  }

  public List<String> getDisplayTypes() {
    return this.displayTypes;
  }

  public void setDisplayTypes(final List<String> displayTypes) {
    this.displayTypes = displayTypes;
  }

  public String getListName() {
    return this.listName;
  }

  public void setListName(final String listName) {
    this.listName = listName;
  }

  public DataTypeAttribute getAttribute() {
    return this.attribute;
  }

  public void setAttribute(final DataTypeAttribute attribute) {
    this.attribute = attribute;
  }
}
