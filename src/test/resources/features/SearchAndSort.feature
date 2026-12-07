Feature: Search, sort and open a product

  Scenario: Search Women Clothes, sort by New Arrivals and open a product
    Given I open the Steve Madden home page
    When I search for "Women Clothes" in the header
    And I click the search submit icon
    And I click the first icon on the results page
    And I sort the results by "New Arrivals"
    And I open the product "Brooted Olive Satchel"
    Then I print the product page details