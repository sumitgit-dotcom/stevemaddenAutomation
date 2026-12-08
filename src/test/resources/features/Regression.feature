@regression
Feature: Steve Madden India regression suite

  Background:
    Given I open the Steve Madden home page

  # ---------- Navigation and links ----------

  @nav
  Scenario Outline: RG01 - Header menu opens a listing
    When I click "<menu>" in the header
    Then I should see at least one product on the page

    Examples:
      | menu      |
      | WOMEN     |
      | MEN       |
      | NEW & NOW |

  @nav
  Scenario: RG02 - Home page title and header
    Then the page title should not be empty
    And the header should be visible

  @nav
  Scenario: RG03 - Collect all home page links
    When I collect all clickable links
    Then I print the links

  @nav
  Scenario: RG04 - Home page links are not broken
    Then none of the first 20 links should return 404 or 500

  # ---------- Search ----------

  @search
  Scenario Outline: RG05 - Search returns relevant results
    When I search for "<term>" in the header
    And I click the search submit icon
    Then the results should contain "<expected>"

    Examples:
      | term          | expected |
      | Women Clothes | women    |
      | Flats         | flat     |
      | Sandals       | sandal   |
      | Handbags      | bag      |

  @search
  Scenario: RG06 - Search with no matches
    When I search for "zzzzqqqq" in the header
    And I click the search submit icon
    Then I should see a no results message

  @search
  Scenario: RG07 - Special characters do not break search
    When I search for "@#$%^&" in the header
    And I click the search submit icon
    Then the page title should not be empty

  @search
  Scenario: RG08 - Search suggestions appear
    When I search for "Flats" in the header
    Then I should see search suggestions

  @search
  Scenario: RG09 - Exact product name search
    When I search for "ANDREYA-IN Gold Flats" in the header
    And I click the search submit icon
    Then the results should contain "ANDREYA"

  # ---------- Listing page ----------

  @plp
  Scenario: RG10 - Apply a filter
    When I click "WOMEN" in the header
    And I apply the filter "Size" with value "6"
    Then the product count should be less than before

  @plp
  Scenario: RG11 - Clear filters
    When I click "WOMEN" in the header
    And I apply the filter "Size" with value "6"
    And I clear all filters
    Then the product count should return to the original

  @plp
  Scenario: RG12 - Sort by price low to high
    When I click "WOMEN" in the header
    And I sort the results by "Price: Low to High"
    Then the listed prices should be in ascending order
      @plp
  Scenario: RG12b - Sort by price high to low
    When I click "WOMEN" in the header
    And I sort the results by "Price: High to Low"
    Then the listed prices should be in descending order

  @plp
  Scenario: RG13 - Sort by New Arrivals
    When I click "WOMEN" in the header
    And I sort the results by "New Arrivals"
    Then I should see at least one product on the page

  @plp
  Scenario: RG14 - Load more products
    When I click "WOMEN" in the header
    And I load more products
    Then the product count should increase

  @plp
  Scenario: RG15 - NEW and NOW shows an item count
    When I click NEW and NOW in the header
    And I click the icon on the listing page
    Then I print the total number of items

  @plp
  Scenario: RG16 - Listing survives a refresh
    When I click "WOMEN" in the header
    And I refresh the page
    Then I should see at least one product on the page

  # ---------- Product page ----------

  @pdp
  Scenario: RG17 - Product images load
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    Then the product images should be visible

  @pdp
  Scenario: RG18 - Product name, price and description
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    Then the product name should be shown
    And the product price should start with the rupee symbol
    And the product description should not be empty

  @pdp
  Scenario: RG19 - Sizes are listed and unavailable ones are marked
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    Then any unavailable size should be disabled

  @pdp
  Scenario: RG20 - Select a size
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"

  @pdp
  Scenario: RG21 - Valid pincode delivery check
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I enter pincode "452010" in the delivery check
    And I click the delivery check icon

  @pdp
  Scenario: RG22 - Invalid pincode shows an error
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I enter pincode "000000" in the delivery check
    And I click the delivery check icon
    Then I should see a pincode error message

  @pdp
  Scenario: RG23 - Wishlist icon responds
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I click the wishlist icon
    Then the item should be wishlisted or a login prompt should appear

  # ---------- Cart ----------

  @cart
  Scenario: RG24 - Add to cart and see it in the cart
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    Then the cart should contain "ANDREYA-IN Gold Flats" in size "6"

  @cart
  Scenario: RG25 - Remove an item
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    And I remove the first cart item
    Then the cart should be empty

  @cart
  Scenario: RG26 - Add without a size is blocked
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I click add to cart
    Then I should see a size warning
    And the cart should not change

  @cart
  Scenario: RG27 - Change quantity updates the total
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    And I set the quantity to "2"
    Then the cart total should update

  @cart
  Scenario: RG28 - Cart persists after a refresh
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I refresh the page
    And I open the cart
    Then the cart should contain "ANDREYA-IN Gold Flats" in size "6"

  @cart
  Scenario: RG29 - Invalid coupon is rejected
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    And I apply the coupon "INVALID123"
    Then I should see a coupon error message

  @cart
  Scenario: RG30 - Empty cart state
    When I open the cart
    Then the cart should be empty

  # ---------- Checkout ----------

  @checkout
  Scenario: RG31 - Proceed to checkout from the cart
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    And I select size "6"
    And I click add to cart
    And I open the cart
    And I click proceed to checkout
    Then the login or address step should open

  @checkout
  Scenario: RG32 - Checkout with an empty cart
    When I open the cart
    And I click proceed to checkout
    Then I should see an empty cart message

  @checkout @needslogin
  Scenario: RG33 - Address form validates required fields
    When I go to the address form
    And I submit the address form empty
    Then I should see required field errors

  # ---------- Account ----------

  @account
  Scenario: RG34 - Login page shows the expected fields
    When I click the first link in the header
    Then the login page should show the mobile field, terms checkbox and GET OTP button

  @account
  Scenario: RG35 - Short mobile number is rejected
    When I click the first link in the header
    And I enter mobile number "88712"
    And I accept the terms and privacy checkbox
    Then GET OTP should be disabled or show an error

  @account
  Scenario: RG36 - Terms must be accepted
    When I click the first link in the header
    And I enter mobile number "8871220199"
    Then GET OTP should be disabled or show an error

  @account @otp
  Scenario: RG37 - OTP request (sends a real SMS)
    When I click the first link in the header
    And I enter mobile number "8871220199"
    And I accept the terms and privacy checkbox
    And I click the GET OTP button
    Then I wait for the OTP element to appear
    And I print the result

  # ---------- Footer ----------

  @footer
  Scenario Outline: RG38 - Footer pages open
    When I click the footer link "<link>"
    Then the page should load with content

        Examples:
      | link             |
      | Return Policy    |
      | Shipping Policy  |
      | Contact Us       |
      | Privacy Policy   |
      | FAQ              |
      | Store Locator    |

  @footer
  Scenario: RG39 - Newsletter rejects a bad email
    When I enter newsletter email "not-an-email"
    And I submit the newsletter form
    Then I should see an email error message

  # ---------- Responsive ----------

  @responsive
  Scenario Outline: RG40 - Site works at other screen sizes
    When I resize the browser to <width> by <height>
    Then the mobile menu should be usable
    And the product listing should be visible

    Examples:
      | width | height |
      | 390   | 844    |
      | 768   | 1024   |