@smoke
Feature: Steve Madden India smoke suite

  Background:
    Given I open the Steve Madden home page

  # ---------- Home and navigation ----------

  @core @wip
  Scenario: SM01 - Home page loads
    Then the page title should not be empty
    And the header should be visible

  @ready
  Scenario: SM02 - All header and footer links are collected
    When I collect all clickable links
    Then I print the links

  @ready
  Scenario: SM03 - NEW and NOW listing shows a product count
    When I click NEW and NOW in the header
    And I click the icon on the listing page
    Then I print the total number of items

  @core @wip
  Scenario Outline: SM03b - Main menus open a listing
    When I click "<menu>" in the header
    Then I should see at least one product on the page

    Examples:
      | menu |
      | WOMEN |
      | MEN   |

  # ---------- Search and listing ----------

  @core @ready
  Scenario: SM06 - Search shows results
    When I search for "Women Clothes" in the header
    And I click the search submit icon
    And I click the first icon on the results page

  @ready
  Scenario: SM05 - Sort results by New Arrivals and open a product
    When I search for "Women Clothes" in the header
    And I click the search submit icon
    And I click the first icon on the results page
    And I sort the results by "New Arrivals"
    And I open the product "Brooted Olive Satchel"
    Then I print the product page details

  @extended @wip
  Scenario: SM07 - Search with no matches shows a message
    When I search for "zzzzqqqq" in the header
    And I click the search submit icon
    Then I should see a no results message

  @extended @wip
  Scenario: SM21 - Apply a filter on a listing
    When I click "WOMEN" in the header
    And I apply the filter "Size" with value "6"
    Then the product count should be less than before

  @extended @wip
  Scenario: SM22 - Clear filters
    When I click "WOMEN" in the header
    And I apply the filter "Size" with value "6"
    And I clear all filters
    Then the product count should return to the original

  @core @extended @wip
  Scenario: SM23 - Sort by price low to high
    When I click "WOMEN" in the header
    And I sort the results by "Price: Low to High"
    Then the listed prices should be in ascending order

  @extended @wip
  Scenario: SM24 - More products load
    When I click "WOMEN" in the header
    And I load more products
    Then the product count should increase

  @extended @wip
  Scenario: SM25 - Search by product name
    When I search for "Gold Flats" in the header
    And I click the search submit icon
    Then the results should contain "Gold Flats"

  @extended @wip
  Scenario: SM26 - Search suggestions appear while typing
    When I search for "Flats" in the header
    Then I should see search suggestions

  # ---------- Product page ----------

  @core @ready
  Scenario: SM08 - Open a product
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    Then I print the product page details

  @core @ready
  Scenario: SM09 - Select a size
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"

  @extended @ready
  Scenario: SM10 - Pincode delivery check
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I enter pincode "452010" in the delivery check
    And I click the delivery check icon

  @extended @wip
  Scenario: SM27 - Product images are shown
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    Then the product images should be visible

  @core @wip
  Scenario: SM28 - Product name, price and description are shown
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    Then the product name should be shown
    And the product price should start with the rupee symbol
    And the product description should not be empty

  @extended @wip
  Scenario: SM29 - Out of stock size cannot be added
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    Then any unavailable size should be disabled

  @extended @wip
  Scenario: SM30 - Wishlist icon responds
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I click the wishlist icon
    Then the item should be wishlisted or a login prompt should appear

  @extended @wip
  Scenario: SM31 - Invalid pincode shows an error
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I enter pincode "000000" in the delivery check
    And I click the delivery check icon
    Then I should see a pincode error message

  # ---------- Cart ----------

  @core @ready
  Scenario: SM11 - Add a product to the cart
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    Then I print the cart result

  @core @wip
  Scenario: SM12 - Cart shows the added item
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    Then the cart should contain "ANDREYA-IN Gold Flats" in size "6"

  @extended @wip
  Scenario: SM13 - Remove an item from the cart
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    And I remove the first cart item
    Then the cart should be empty

  @extended @wip
  Scenario: SM14 - Add to cart without a size
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I click add to cart
    Then I should see a size warning
    And the cart should not change

  @core @extended @wip
  Scenario: SM32 - Change quantity in the cart
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    And I set the quantity to "2"
    Then the cart total should update

  @extended @wip
  Scenario: SM33 - Cart persists after a refresh
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I refresh the page
    And I open the cart
    Then the cart should contain "ANDREYA-IN Gold Flats" in size "6"

  @extended @wip
  Scenario: SM34 - Invalid coupon code is rejected
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    And I apply the coupon "INVALID123"
    Then I should see a coupon error message

  # ---------- Checkout ----------

  @core @wip
  Scenario: SM17 - Proceed to checkout
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    And I click proceed to checkout
    Then the login or address step should open

  @extended @wip
  Scenario: SM35 - Checkout with an empty cart
    When I open the cart
    And I click proceed to checkout
    Then I should see an empty cart message

  @extended @wip
  Scenario: SM36 - Address form validates required fields
    When I go to the address form
    And I submit the address form empty
    Then I should see required field errors

  # ---------- Login ----------

  @wip
  Scenario: SM15 - Login page opens
    When I click the first link in the header
    Then the login page should show the mobile field, terms checkbox and GET OTP button

  @otp @ready
  Scenario: SM16 - Mobile number entry and GET OTP (sends a real SMS)
    When I click the first link in the header
    And I enter mobile number "8871220199"
    And I accept the terms and privacy checkbox
    And I click the GET OTP button
    Then I wait for the OTP element to appear
    And I print the result

  @extended @wip
  Scenario: SM37 - Short mobile number is rejected
    When I click the first link in the header
    And I enter mobile number "88712"
    And I accept the terms and privacy checkbox
    Then GET OTP should be disabled or show an error

  @extended @wip
  Scenario: SM38 - GET OTP blocked without accepting terms
    When I click the first link in the header
    And I enter mobile number "8871220199"
    Then GET OTP should be disabled or show an error

  # ---------- Footer and quality ----------

  @extended @wip
  Scenario Outline: SM18 and SM39 - Footer pages open
    When I click the footer link "<link>"
    Then the page should load with content

    Examples:
      | link     |
      | Shipping |
      | Returns  |
      | Contact  |

  @extended @wip
  Scenario: SM40 - Newsletter rejects a bad email
    When I enter newsletter email "not-an-email"
    And I submit the newsletter form
    Then I should see an email error message

  @extended @wip
  Scenario: SM41 - Site works in a mobile viewport
    When I resize the browser to 390 by 844
    Then the mobile menu should be usable
    And the product listing should be visible

  @extended @wip
  Scenario: SM42 - Home page links are not broken
    When I collect all clickable links
    Then none of the first 20 links should return 404 or 500