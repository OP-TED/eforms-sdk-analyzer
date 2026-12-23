@tedefo-5457
Feature: Fields - SDK 2 fwd metadata is loaded as its own facts, with integrity rules
  TEDEFO-5457: fields/fwd/fields.json, fields/fwd/nodes.json, fields/fwd/data-types.json,
  fields/fwd/business-entity-hierarchy.json, fields/fwd/business-entity-properties.json,
  fields/fwd/business-entity-composition.json and validation/dependencies.json are each loaded
  into their own facts, separate from fields/fields.json. Each new data store has at least one
  integrity rule, exercised below with one valid and one invalid case.
  Test files under "src/test/resources/eforms-sdk-tests/tedefo-5457"

  Scenario: Every field identifier is unique in fields/fwd/fields.json - valid
    Given The following rules
      | Every field identifier is unique in fields/fwd/fields.json |
    And A "tedefo-5457/fwd-field-id-unique" folder with "valid" files
    When I load all fwd fields
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every field identifier is unique in fields/fwd/fields.json - invalid
    Given The following rules
      | Every field identifier is unique in fields/fwd/fields.json |
    And A "tedefo-5457/fwd-field-id-unique" folder with "invalid" files
    When I load all fwd fields
    And I execute validation
    Then Rule "Every field identifier is unique in fields/fwd/fields.json" should have been fired
    And I should get 2 SDK validation errors

  Scenario: Every field's parent node exists in fields/fwd/nodes.json - valid
    Given The following rules
      | Every field's parent node exists in fields/fwd/nodes.json |
    And A "tedefo-5457/fwd-field-parent-exists" folder with "valid" files
    When I load all fwd fields
    And I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every field's parent node exists in fields/fwd/nodes.json - invalid
    Given The following rules
      | Every field's parent node exists in fields/fwd/nodes.json |
    And A "tedefo-5457/fwd-field-parent-exists" folder with "invalid" files
    When I load all fwd fields
    And I load all fwd nodes
    And I execute validation
    Then Rule "Every field's parent node exists in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every node identifier is unique in fields/fwd/nodes.json - valid
    Given The following rules
      | Every node identifier is unique in fields/fwd/nodes.json |
    And A "tedefo-5457/fwd-node-id-unique" folder with "valid" files
    When I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every node identifier is unique in fields/fwd/nodes.json - invalid
    Given The following rules
      | Every node identifier is unique in fields/fwd/nodes.json |
    And A "tedefo-5457/fwd-node-id-unique" folder with "invalid" files
    When I load all fwd nodes
    And I execute validation
    Then Rule "Every node identifier is unique in fields/fwd/nodes.json" should have been fired
    And I should get 2 SDK validation errors

  Scenario: Every non-root node's parent exists in fields/fwd/nodes.json - valid
    Given The following rules
      | Every non-root node's parent exists in fields/fwd/nodes.json |
    And A "tedefo-5457/fwd-node-parent-exists" folder with "valid" files
    When I load all fwd nodes
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every non-root node's parent exists in fields/fwd/nodes.json - invalid
    Given The following rules
      | Every non-root node's parent exists in fields/fwd/nodes.json |
    And A "tedefo-5457/fwd-node-parent-exists" folder with "invalid" files
    When I load all fwd nodes
    And I execute validation
    Then Rule "Every non-root node's parent exists in fields/fwd/nodes.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every data type is declared once in fields/fwd/data-types.json - valid
    Given The following rules
      | Every data type is declared once in fields/fwd/data-types.json |
    And A "tedefo-5457/fwd-data-type-unique" folder with "valid" files
    When I load all fwd data types
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every data type is declared once in fields/fwd/data-types.json - invalid
    Given The following rules
      | Every data type is declared once in fields/fwd/data-types.json |
    And A "tedefo-5457/fwd-data-type-unique" folder with "invalid" files
    When I load all fwd data types
    And I execute validation
    Then Rule "Every data type is declared once in fields/fwd/data-types.json" should have been fired
    And I should get 2 SDK validation errors

  Scenario: Every field's type is a declared data type in fields/fwd/data-types.json - valid
    Given The following rules
      | Every field's type is a declared data type in fields/fwd/data-types.json |
    And A "tedefo-5457/fwd-field-type-is-data-type" folder with "valid" files
    When I load all fwd fields
    And I load all fwd data types
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every field's type is a declared data type in fields/fwd/data-types.json - invalid
    Given The following rules
      | Every field's type is a declared data type in fields/fwd/data-types.json |
    And A "tedefo-5457/fwd-field-type-is-data-type" folder with "invalid" files
    When I load all fwd fields
    And I load all fwd data types
    And I execute validation
    Then Rule "Every field's type is a declared data type in fields/fwd/data-types.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every business entity's parent exists in fields/fwd/business-entity-hierarchy.json - valid
    Given The following rules
      | Every business entity's parent exists in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5457/fwd-business-entity-parent-exists" folder with "valid" files
    When I load the fwd business entity hierarchy
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every business entity's parent exists in fields/fwd/business-entity-hierarchy.json - invalid
    Given The following rules
      | Every business entity's parent exists in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5457/fwd-business-entity-parent-exists" folder with "invalid" files
    When I load the fwd business entity hierarchy
    And I execute validation
    Then Rule "Every business entity's parent exists in fields/fwd/business-entity-hierarchy.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every node's business entity exists in fields/fwd/business-entity-hierarchy.json - valid
    Given The following rules
      | Every node's business entity exists in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5457/fwd-node-business-entity-exists" folder with "valid" files
    When I load all fwd nodes
    And I load the fwd business entity hierarchy
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every node's business entity exists in fields/fwd/business-entity-hierarchy.json - invalid
    Given The following rules
      | Every node's business entity exists in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5457/fwd-node-business-entity-exists" folder with "invalid" files
    When I load all fwd nodes
    And I load the fwd business entity hierarchy
    And I execute validation
    Then Rule "Every node's business entity exists in fields/fwd/business-entity-hierarchy.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every business entity property's entity exists in fields/fwd/business-entity-hierarchy.json - valid
    Given The following rules
      | Every business entity property's entity exists in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5457/fwd-business-entity-property-entity-exists" folder with "valid" files
    When I load the fwd business entity properties
    And I load the fwd business entity hierarchy
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every business entity property's entity exists in fields/fwd/business-entity-hierarchy.json - invalid
    Given The following rules
      | Every business entity property's entity exists in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5457/fwd-business-entity-property-entity-exists" folder with "invalid" files
    When I load the fwd business entity properties
    And I load the fwd business entity hierarchy
    And I execute validation
    Then Rule "Every business entity property's entity exists in fields/fwd/business-entity-hierarchy.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every entity type in the business entity composition exists in fields/fwd/business-entity-hierarchy.json - valid
    Given The following rules
      | Every entity type in the business entity composition exists in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5457/fwd-composition-entity-type-exists" folder with "valid" files
    When I load the fwd business entity composition
    And I load the fwd business entity hierarchy
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every entity type in the business entity composition exists in fields/fwd/business-entity-hierarchy.json - invalid
    Given The following rules
      | Every entity type in the business entity composition exists in fields/fwd/business-entity-hierarchy.json |
    And A "tedefo-5457/fwd-composition-entity-type-exists" folder with "invalid" files
    When I load the fwd business entity composition
    And I load the fwd business entity hierarchy
    And I execute validation
    Then Rule "Every entity type in the business entity composition exists in fields/fwd/business-entity-hierarchy.json" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every field referenced in validation/dependencies.json exists - valid
    Given The following rules
      | Every field referenced in validation/dependencies.json exists |
    And A "tedefo-5457/fwd-dependency-field-exists" folder with "valid" files
    When I load all fields
    And I load the fwd dependencies
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every field referenced in validation/dependencies.json exists - invalid
    Given The following rules
      | Every field referenced in validation/dependencies.json exists |
    And A "tedefo-5457/fwd-dependency-field-exists" folder with "invalid" files
    When I load all fields
    And I load the fwd dependencies
    And I execute validation
    Then Rule "Every field referenced in validation/dependencies.json exists" should have been fired
    And I should get 1 SDK validation error

  Scenario: Every node referenced in validation/dependencies.json exists - valid
    Given The following rules
      | Every node referenced in validation/dependencies.json exists |
    And A "tedefo-5457/fwd-dependency-node-exists" folder with "valid" files
    When I load all nodes
    And I load the fwd dependencies
    And I execute validation
    Then I should get 0 SDK validation errors

  Scenario: Every node referenced in validation/dependencies.json exists - invalid
    Given The following rules
      | Every node referenced in validation/dependencies.json exists |
    And A "tedefo-5457/fwd-dependency-node-exists" folder with "invalid" files
    When I load all nodes
    And I load the fwd dependencies
    And I execute validation
    Then Rule "Every node referenced in validation/dependencies.json exists" should have been fired
    And I should get 1 SDK validation error
