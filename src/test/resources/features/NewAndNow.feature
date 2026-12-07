Feature: New and Now listing

  Scenario: Print total items in New and Now
    Given I open the Steve Madden home page
    When I click NEW and NOW in the header
    And I click the icon on the listing page
    Then I print the total number of items