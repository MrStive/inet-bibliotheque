Feature: Demo API

  Scenario: Create and fetch a demo
    Given I create a demo named "E2E demo" with description "Demo created from cucumber flow."
    Then the last response status should be 201
    When I fetch the created demo
    Then the last response status should be 200
    And the fetched demo should have name "E2E demo" and description "Demo created from cucumber flow."

  Scenario: Create and list demos
    Given I create a demo named "List demo" with description "Demo used for collection assertions."
    Then the last response status should be 201
    When I fetch all demos
    Then the last response status should be 200
    And the fetched demo list should contain the created demo

  Scenario: Reject invalid demo payload
    When I try to create an invalid demo
    Then the last response status should be 400
    And the last response body should contain the error code "INVALID_REQUEST"
