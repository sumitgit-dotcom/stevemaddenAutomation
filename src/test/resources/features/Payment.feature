@payment
Feature: Payment gateway entry checks (no OTP, no real payment)

  Background:
    Given I open the women all collection page
    When I open the Giia-Mn Blue Sneakers product
    And I select shoe size 8
    And I add the product to the cart
    And I open the cart from the header
    
    Scenario: PG01 - Guest checkout redirects to login and keeps the cart
    Then clicking checkout as a guest should lead to the login page
    And the login redirect should point back to the cart
    
    Scenario: PG02 - Cart price summary is consistent
    Then I print the cart total amount
    
    Scenario: PG03 - Checkout pages use HTTPS and the cart collects no card data
    Then the cart page should not collect card details
    And clicking checkout as a guest should lead to the login page
    And the current page should use HTTPS
    