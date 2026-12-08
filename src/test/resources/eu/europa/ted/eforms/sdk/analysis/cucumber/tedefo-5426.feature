@tedefo-5426
Feature: View templates - Fields that can be withheld
  TEDEFO-5426: An EFX-2 view template that uses the value of a field that can be withheld
  where a viewer cannot hide it, in an expression or through a variable, gets a warning,
  unless the line names the field after WHEN MASKED or UNLESS MASKED.
  Test files under "src/test/resources/eforms-sdk-tests/tedefo-5426"

  Scenario: An EFX-2 template uses the value of a field that can be withheld in an expression
    Given A "tedefo-5426" folder with "invalid" files
    When I execute EFX "templates" validation
    Then I should get 1 EFX validation warnings
    And I should get 0 EFX validation errors

  Scenario: An EFX-2 template uses fields that can be withheld only where a viewer can hide them
    Given A "tedefo-5426" folder with "valid" files
    When I execute EFX "templates" validation
    Then I should get 0 EFX validation warnings
    And I should get 0 EFX validation errors
