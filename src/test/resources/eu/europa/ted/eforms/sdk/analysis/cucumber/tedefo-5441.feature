@tedefo-5441
Feature: Fields - SDK 2 fwd checks ported from fieldsAndNodesRules.drl
  TEDEFO-5441: existing fieldsAndNodesRules.drl checks over fields/fields.json, ported to run
  against the SDK 2 "fwd" facts (fields/fwd/fields.json, fields/fwd/nodes.json,
  fields/fwd/business-entity-hierarchy.json, etc.) where the check applies equally to that shape.
  See the investigation recorded as a comment on TEDEFO-5441 for which rules were ported, which
  stayed SDK-1-only, and why.
  Test files under "src/test/resources/eforms-sdk-tests/tedefo-5441"

  Scenario: All fields are part of an existing business entity in fields/fwd/fields.json - valid
    Given The following rules
      | All fields are part of an existing business entity in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-business-entity-exists" folder with "valid" files
    When I load all fwd fields
    And I load the fwd business entity hierarchy
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: All fields are part of an existing business entity in fields/fwd/fields.json - invalid
    Given The following rules
      | All fields are part of an existing business entity in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-business-entity-exists" folder with "invalid" files
    When I load all fwd fields
    And I load the fwd business entity hierarchy
    And I execute validation
    Then Rule "All fields are part of an existing business entity in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Business entities have a correct label identifier in fields/fwd/business-entity-hierarchy.json - valid
    Given The following rules
      | Business entities have a correct label identifier in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5441/fwd-business-entity-label-exists" folder with "valid" files
    When I load the fwd business entity hierarchy
    And I load all labels
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Business entities have a correct label identifier in fields/fwd/business-entity-hierarchy.json - invalid
    Given The following rules
      | Business entities have a correct label identifier in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5441/fwd-business-entity-label-exists" folder with "invalid" files
    When I load the fwd business entity hierarchy
    And I load all labels
    And I execute validation
    Then Rule "Business entities have a correct label identifier in fields/fwd/business-entity-hierarchy.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Relationships between business entities and nodes are consistent in fields/fwd/business-entity-hierarchy.json - valid
    Given The following rules
      | Relationships between business entities and nodes are consistent in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5441/fwd-business-entity-node-exists" folder with "valid" files
    When I load the fwd business entity hierarchy
    And I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Relationships between business entities and nodes are consistent in fields/fwd/business-entity-hierarchy.json - invalid
    Given The following rules
      | Relationships between business entities and nodes are consistent in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5441/fwd-business-entity-node-exists" folder with "invalid" files
    When I load the fwd business entity hierarchy
    And I load all fwd nodes
    And I execute validation
    Then Rule "Relationships between business entities and nodes are consistent in fields/fwd/business-entity-hierarchy.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Relationships between business entities and identifier fields are consistent in fields/fwd/business-entity-hierarchy.json - valid
    Given The following rules
      | Relationships between business entities and identifier fields are consistent in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5441/fwd-business-entity-identifier-field-exists" folder with "valid" files
    When I load the fwd business entity hierarchy
    And I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Relationships between business entities and identifier fields are consistent in fields/fwd/business-entity-hierarchy.json - invalid
    Given The following rules
      | Relationships between business entities and identifier fields are consistent in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5441/fwd-business-entity-identifier-field-exists" folder with "invalid" files
    When I load the fwd business entity hierarchy
    And I load all fwd fields
    And I execute validation
    Then Rule "Relationships between business entities and identifier fields are consistent in fields/fwd/business-entity-hierarchy.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Relationships between business entities and caption fields are consistent in fields/fwd/business-entity-hierarchy.json - valid
    Given The following rules
      | Relationships between business entities and caption fields are consistent in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5441/fwd-business-entity-caption-field-exists" folder with "valid" files
    When I load the fwd business entity hierarchy
    And I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Relationships between business entities and caption fields are consistent in fields/fwd/business-entity-hierarchy.json - invalid
    Given The following rules
      | Relationships between business entities and caption fields are consistent in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5441/fwd-business-entity-caption-field-exists" folder with "invalid" files
    When I load the fwd business entity hierarchy
    And I load all fwd fields
    And I execute validation
    Then Rule "Relationships between business entities and caption fields are consistent in fields/fwd/business-entity-hierarchy.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: The codelist referenced in the codelist property exists in fields/fwd/fields.json - valid
    Given The following rules
      | The codelist referenced in the codelist property exists in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-codelist-exists" folder with "valid" files
    When I load all fwd fields
    And I load all codelists
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: The codelist referenced in the codelist property exists in fields/fwd/fields.json - invalid
    Given The following rules
      | The codelist referenced in the codelist property exists in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-codelist-exists" folder with "invalid" files
    When I load all fwd fields
    And I load all codelists
    And I execute validation
    Then Rule "The codelist referenced in the codelist property exists in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Fields corresponding to XML attributes have the expected information in fields/fwd/fields.json - valid
    Given The following rules
      | Fields corresponding to XML attributes have the expected information in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-attribute-info" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Fields corresponding to XML attributes have the expected information in fields/fwd/fields.json - invalid
    Given The following rules
      | Fields corresponding to XML attributes have the expected information in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-attribute-info" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Fields corresponding to XML attributes have the expected information in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Relationships between fields for element and attribute are consistent in fields/fwd/fields.json - valid
    Given The following rules
      | Relationships between fields for element and attribute are consistent in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-element-attribute-relationship" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Relationships between fields for element and attribute are consistent in fields/fwd/fields.json - invalid
    Given The following rules
      | Relationships between fields for element and attribute are consistent in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-element-attribute-relationship" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Relationships between fields for element and attribute are consistent in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: All fields of type code have a codelist property in fields/fwd/fields.json - valid
    Given The following rules
      | All fields of type code have a codelist property in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-code-type-has-codelist" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: All fields of type code have a codelist property in fields/fwd/fields.json - invalid
    Given The following rules
      | All fields of type code have a codelist property in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-code-type-has-codelist" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "All fields of type code have a codelist property in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Absolute XPath of field is not equal to the absolute XPath of a node in fields/fwd - valid
    Given The following rules
      | Absolute XPath of field is not equal to the absolute XPath of a node in fields/fwd |
    And A "tedefo-5441/fwd-field-xpath-not-equal-node" folder with "valid" files
    When I load all fwd fields
    And I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Absolute XPath of field is not equal to the absolute XPath of a node in fields/fwd - invalid
    Given The following rules
      | Absolute XPath of field is not equal to the absolute XPath of a node in fields/fwd |
    And A "tedefo-5441/fwd-field-xpath-not-equal-node" folder with "invalid" files
    When I load all fwd fields
    And I load all fwd nodes
    And I execute validation
    Then Rule "Absolute XPath of field is not equal to the absolute XPath of a node in fields/fwd" should have been fired
    And I should get 1 SDK validation error

  Scenario: Absolute XPath of field is not equal to the absolute XPath of another field in fields/fwd/fields.json - valid
    Given The following rules
      | Absolute XPath of field is not equal to the absolute XPath of another field in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-xpath-unique" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Absolute XPath of field is not equal to the absolute XPath of another field in fields/fwd/fields.json - invalid
    Given The following rules
      | Absolute XPath of field is not equal to the absolute XPath of another field in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-xpath-unique" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Absolute XPath of field is not equal to the absolute XPath of another field in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Absolute XPath of node is not equal to the absolute XPath of another node in fields/fwd/nodes.json - valid
    Given The following rules
      | Absolute XPath of node is not equal to the absolute XPath of another node in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-xpath-unique" folder with "valid" files
    When I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Absolute XPath of node is not equal to the absolute XPath of another node in fields/fwd/nodes.json - invalid
    Given The following rules
      | Absolute XPath of node is not equal to the absolute XPath of another node in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-xpath-unique" folder with "invalid" files
    When I load all fwd nodes
    And I execute validation
    Then Rule "Absolute XPath of node is not equal to the absolute XPath of another node in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Relative XPath of field does not contain an ascending step in fields/fwd/fields.json - valid
    Given The following rules
      | Relative XPath of field does not contain an ascending step in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-xpath-relative-no-ascending-step" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Relative XPath of field does not contain an ascending step in fields/fwd/fields.json - invalid
    Given The following rules
      | Relative XPath of field does not contain an ascending step in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-xpath-relative-no-ascending-step" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Relative XPath of field does not contain an ascending step in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Relative XPath of node does not contain an ascending step in fields/fwd/nodes.json - valid
    Given The following rules
      | Relative XPath of node does not contain an ascending step in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-xpath-relative-no-ascending-step" folder with "valid" files
    When I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Relative XPath of node does not contain an ascending step in fields/fwd/nodes.json - invalid
    Given The following rules
      | Relative XPath of node does not contain an ascending step in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-xpath-relative-no-ascending-step" folder with "invalid" files
    When I load all fwd nodes
    And I execute validation
    Then Rule "Relative XPath of node does not contain an ascending step in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every node has at least one child in fields/fwd/nodes.json - valid
    Given The following rules
      | Every node has at least one child in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-has-child" folder with "valid" files
    When I load all fwd nodes
    And I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every node has at least one child in fields/fwd/nodes.json - invalid
    Given The following rules
      | Every node has at least one child in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-has-child" folder with "invalid" files
    When I load all fwd nodes
    And I load all fwd fields
    And I execute validation
    Then Rule "Every node has at least one child in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: There are no loops in the node structure in fields/fwd/nodes.json - valid
    Given The following rules
      | There are no loops in the node structure in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-no-loop" folder with "valid" files
    When I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: There are no loops in the node structure in fields/fwd/nodes.json - invalid
    Given The following rules
      | There are no loops in the node structure in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-no-loop" folder with "invalid" files
    When I load all fwd nodes
    And I execute validation
    Then Rule "There are no loops in the node structure in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: The absolute XPath of every node is consistent with its parent and its relative XPath in fields/fwd/nodes.json - valid
    Given The following rules
      | The absolute XPath of every node is consistent with its parent and its relative XPath in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-xpath-consistent-with-parent" folder with "valid" files
    When I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: The absolute XPath of every node is consistent with its parent and its relative XPath in fields/fwd/nodes.json - invalid
    Given The following rules
      | The absolute XPath of every node is consistent with its parent and its relative XPath in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-xpath-consistent-with-parent" folder with "invalid" files
    When I load all fwd nodes
    And I execute validation
    Then Rule "The absolute XPath of every node is consistent with its parent and its relative XPath in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: The absolute XPath of every field is consistent with its parent and its relative XPath in fields/fwd/fields.json - valid
    Given The following rules
      | The absolute XPath of every field is consistent with its parent and its relative XPath in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-xpath-consistent-with-parent" folder with "valid" files
    When I load all fwd fields
    And I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: The absolute XPath of every field is consistent with its parent and its relative XPath in fields/fwd/fields.json - invalid
    Given The following rules
      | The absolute XPath of every field is consistent with its parent and its relative XPath in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-xpath-consistent-with-parent" folder with "invalid" files
    When I load all fwd fields
    And I load all fwd nodes
    And I execute validation
    Then Rule "The absolute XPath of every field is consistent with its parent and its relative XPath in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every field has an XSD sequence order in fields/fwd/fields.json - valid
    Given The following rules
      | Every field has an XSD sequence order in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-has-xsd-sequence-order" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every field has an XSD sequence order in fields/fwd/fields.json - invalid
    Given The following rules
      | Every field has an XSD sequence order in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-has-xsd-sequence-order" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Every field has an XSD sequence order in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every non-root node has an XSD sequence order in fields/fwd/nodes.json - valid
    Given The following rules
      | Every non-root node has an XSD sequence order in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-has-xsd-sequence-order" folder with "valid" files
    When I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every non-root node has an XSD sequence order in fields/fwd/nodes.json - invalid
    Given The following rules
      | Every non-root node has an XSD sequence order in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-has-xsd-sequence-order" folder with "invalid" files
    When I load all fwd nodes
    And I execute validation
    Then Rule "Every non-root node has an XSD sequence order in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every field has XSD sequence order consistent with relative xpath in fields/fwd/fields.json - valid
    Given The following rules
      | Every field has XSD sequence order consistent with relative xpath in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-xsd-sequence-order-consistent" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every field has XSD sequence order consistent with relative xpath in fields/fwd/fields.json - invalid
    Given The following rules
      | Every field has XSD sequence order consistent with relative xpath in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-xsd-sequence-order-consistent" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Every field has XSD sequence order consistent with relative xpath in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every non-root node has XSD sequence order consistent with relative xpath in fields/fwd/nodes.json - valid
    Given The following rules
      | Every non-root node has XSD sequence order consistent with relative xpath in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-xsd-sequence-order-consistent" folder with "valid" files
    When I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every non-root node has XSD sequence order consistent with relative xpath in fields/fwd/nodes.json - invalid
    Given The following rules
      | Every non-root node has XSD sequence order consistent with relative xpath in fields/fwd/nodes.json |
    And A "tedefo-5441/fwd-node-xsd-sequence-order-consistent" folder with "invalid" files
    When I load all fwd nodes
    And I execute validation
    Then Rule "Every non-root node has XSD sequence order consistent with relative xpath in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: The notice subtype referenced in field constraints exists in fields/fwd/fields.json - valid
    Given The following rules
      | The notice subtype referenced in field constraints exists in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-notice-subtype-exists" folder with "valid" files
    When I load all fwd fields
    And I load all notice types
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: The notice subtype referenced in field constraints exists in fields/fwd/fields.json - invalid
    Given The following rules
      | The notice subtype referenced in field constraints exists in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-notice-subtype-exists" folder with "invalid" files
    When I load all fwd fields
    And I load all notice types
    And I execute validation
    Then Rule "The notice subtype referenced in field constraints exists in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Field is present in the notice type definitions for which it is mandatory in fields/fwd/fields.json - valid
    Given The following rules
      | Field is present in the notice type definitions for which it is mandatory in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-mandatory-present-in-notice-type" folder with "valid" files
    When I load all fwd fields
    And I load all notice types
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Field is present in the notice type definitions for which it is mandatory in fields/fwd/fields.json - invalid
    Given The following rules
      | Field is present in the notice type definitions for which it is mandatory in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-mandatory-present-in-notice-type" folder with "invalid" files
    When I load all fwd fields
    And I load all notice types
    And I execute validation
    Then Rule "Field is present in the notice type definitions for which it is mandatory in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: The labels referenced in field properties exist in fields/fwd/fields.json - valid
    Given The following rules
      | The labels referenced in field properties exist in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-label-exists" folder with "valid" files
    When I load all fwd fields
    And I load all labels
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: The labels referenced in field properties exist in fields/fwd/fields.json - invalid
    Given The following rules
      | The labels referenced in field properties exist in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-label-exists" folder with "invalid" files
    When I load all fwd fields
    And I load all labels
    And I execute validation
    Then Rule "The labels referenced in field properties exist in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Field constraints do not have duplicate notice types identifiers in fields/fwd/fields.json - valid
    Given The following rules
      | Field constraints do not have duplicate notice types identifiers in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-no-duplicate-notice-types" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Field constraints do not have duplicate notice types identifiers in fields/fwd/fields.json - invalid
    Given The following rules
      | Field constraints do not have duplicate notice types identifiers in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-no-duplicate-notice-types" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Field constraints do not have duplicate notice types identifiers in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  # Defensive coverage: a collection or nested object that the current mdm-lib exporter always
  # populates by construction, but that this analyzer has no way to guarantee for every SDK
  # folder it might ever be pointed at (hand-edited content, a different/older/future exporter,
  # or mdm-lib's separate "analyse emd" path, none of which were checked for the same guarantee).
  # The analyzer must not crash on a null/empty/absent one - at worst it should report a finding,
  # same as for any other invalid content.

  Scenario: A codelist property present but with no value does not crash field validation
    Given The following rules
      | All fields of type code have a codelist property in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-codelist-value-missing" folder with "malformed" files
    When I load all fwd fields
    And I execute validation
    Then Rule "All fields of type code have a codelist property in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: An element field with no attributes list at all does not crash field validation
    Given The following rules
      | Relationships between fields for element and attribute are consistent in fields/fwd/fields.json |
    And A "tedefo-5441/fwd-field-attributes-null" folder with "malformed" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Relationships between fields for element and attribute are consistent in fields/fwd/fields.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Empty fields/fwd/fields.json and fields/fwd/nodes.json arrays do not crash any fwd rule
    Given A "tedefo-5441/fwd-fields-and-nodes-empty" folder with "malformed" files
    When I load all fwd fields
    And I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors
