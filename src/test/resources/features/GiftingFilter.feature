@gifting
Feature: Gifting filters

  Scenario: GF01 - Filter Gift Sets by Champagne and verify results
    Given I open the Steve Madden home page
    When I hover over GIFTING in the header
    And I click the GIFT SETS menu option
    Then I verify the Gift Sets listing page is displayed
    When I expand View More in the left filter pane
    And I select the Champagne filter
    Then I verify the Champagne filter is applied
    And I verify gift set results are displayed
    And I print the prices of the filtered gift products