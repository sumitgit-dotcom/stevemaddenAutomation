@sizechart
Feature: Size chart contact details

  Scenario: SC01 - Print customer care and email from the How to measure link
    Given I open the Goldie perfume product page
    When I click SIZE CHART on the product page
    And I click How to measure
    And I click the contact link in the measure pop-up
    Then I print the customer care number and email id from the new tab