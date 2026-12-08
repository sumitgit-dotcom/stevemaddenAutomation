Feature: Add to cart

  Scenario: Add ANDREYA-IN Gold Flats size 6 to cart
    Given I open the Steve Madden home page
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I enter pincode "452010" in the delivery check
    And I click the delivery check icon
    And I click add to cart
    Then I print the cart result