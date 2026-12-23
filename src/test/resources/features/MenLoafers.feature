@menloafers
Feature: Men tie-ups and dress loafers purchase flow

Scenario: ML01 - Add Garrickk loafers to cart, print price summary and click checkout
    Given I launch the Steve Madden site for the loafers flow
    When I hover over the MEN menu
    And I open the Tie-Ups and Dress Loafers collection
    And I expand the Colour filter and pick the second colour
    And I open the Garrickk Black Patent loafers product
    And I select shoe size 12
    And I add the product to the cart
    And I open the bag from the header icon
    Then I print the cart price summary
    And I click checkout