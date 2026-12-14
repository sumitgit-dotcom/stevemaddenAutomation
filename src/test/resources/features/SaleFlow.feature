@sale
Feature: Sale flow

  Scenario: SALE - Filter by gender, sort by New Arrivals and print product details
    Given I open the Steve Madden home page
    When I open SALE from the header
    And I expand the Gender filter
    And I select the Gender filter option
    Then I print the total sale products count
    When I sort sale products by New Arrivals
    And I open the sale product "Previx-N Brown Sneakers"
    Then I print all product details
    
    @product
  Scenario: PD01 - Product price and discount are consistent
    Given I open the Steve Madden home page
    When I open the product page "https://stevemadden.in/product/previx-n-brown-sneakers-96951534?size=12"
    Then I print and validate the product price and discount