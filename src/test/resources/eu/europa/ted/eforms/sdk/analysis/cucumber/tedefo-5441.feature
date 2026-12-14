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
