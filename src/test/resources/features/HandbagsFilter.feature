@handbags
Feature: Handbags listing filter

Scenario: HB01 - Filter Handbags and count products
    Given I open the Steve Madden home page
    When I hover over HANDBAGS in the header
    And I click SHOP ALL under all handbags
    And I open the filter control on the handbags listing
    And I choose the Handbags filter option
    And I choose the second filter value in the list
    Then I print the total number of products after the filter