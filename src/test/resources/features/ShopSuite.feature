@shop
Feature: Steve Madden shop suite - search, filter, pricing and cart

  @search
  Scenario: SR01 - Valid keyword lists products
    Given I open the shop home page
    When I run a header search for "sneakers"
    Then the search results should list at least one product

  @search
  Scenario: SR02 - Unknown keyword shows no results
    Given I open the shop home page
    When I run a header search for "zzqxwv"
    Then the search results should show a no-results message or no products

  @search
  Scenario: SR03 - Special characters do not break the site
    Given I open the shop home page
    When I run a header search for "%%%###"
    Then the site should still be usable after the search

  @filter
  Scenario: FL01 - Colour filter reduces the product count
    Given I open the shop collection page "https://stevemadden.in/collection/men-dress-loafers"
    When I note the number of products listed
    And I apply the second Colour filter
    Then the product count should drop but stay above zero

  @filter
  Scenario: FL02 - Clicking the same Colour filter again restores the count
    Given I open the shop collection page "https://stevemadden.in/collection/men-dress-loafers"
    When I note the number of products listed
    And I apply the second Colour filter
    And I click the same Colour filter again
    Then the shop product count should be restored to the original

  @filter
  Scenario: FL03 - Sort price low to high
    Given I open the shop collection page "https://stevemadden.in/collection/women-all"
    When I sort the listing by "low to high"
    Then the first 12 product prices should be in ascending order

  @filter
  Scenario: FL04 - Sort price high to low
    Given I open the shop collection page "https://stevemadden.in/collection/women-all"
    When I sort the listing by "high to low"
    Then the first 12 product prices should be in descending order

  @pricing
  Scenario: PR01 - Listing, product page and bag show the same prices
    Given I open the shop collection page "https://stevemadden.in/collection/women-all"
    When I note the first product card on the listing
    And I open the noted product page
    Then the product page should show the noted selling price and MRP
    When I pick the first available size and add to cart
    And I open the shopping bag
    Then the bag should show the noted selling price and MRP

  @pricing
  Scenario: PR02 - Discount percentage matches the prices
    Given I open the shop collection page "https://stevemadden.in/collection/women-all"
    Then every listed product discount percentage should match its prices

  @pricing
  Scenario: PR03 - Sale products are discounted
    Given I open the shop home page
    When I open the SALE collection from the header
    Then every listed Sale product should show a discount

  @cart
  Scenario: CT01 - Two products add up correctly
    Given I open the shop collection page "https://stevemadden.in/collection/women-all"
    When I add the first 2 listed products to the cart
    And I open the shopping bag
    Then the bag subtotal should equal the sum of the added products

  @cart
  Scenario: CT02 - Bag survives a page refresh
    Given I open the shop collection page "https://stevemadden.in/collection/women-all"
    When I add the first 1 listed products to the cart
    And I open the shopping bag
    Then the bag total should be unchanged after a page refresh

  @cart
  Scenario: CT03 - Empty bag shows no price summary
    Given I open the bag page directly in a new session
    Then the bag should not show a price summary