@cartflow
Feature: Add to cart and verify cart page

Scenario: CF01 - Add Giia-Mn Blue Sneakers to cart and verify details and total
    Given I open the women all collection page
    When I open the Giia-Mn Blue Sneakers product
    And I select shoe size 8
    And I check delivery time for pincode "452010"
    And I add the product to the cart
    And I open the cart from the header
    Then the cart should show the selected product details
    And I print the cart total amount