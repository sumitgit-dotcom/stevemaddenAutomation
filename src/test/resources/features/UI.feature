@ui
Feature: Steve Madden India UI suite

  Background:
    Given I open the Steve Madden home page

  # ---------- Header ----------

  @layout
  Scenario Outline: UI01 - Header menus are visible
    Then the menu "<menu>" should be visible in the header

    Examples:
      | menu        |
      | NEW & NOW   |
      | WOMEN       |
      | MEN         |
      | HANDBAGS    |
      | ACCESSORIES |
      | GIFTING     |
      | SALE        |

  @layout
  Scenario: UI02 - Logo and cart link are visible
    Then the site logo should be visible
    And the cart link should be visible

  # ---------- Footer ----------

  @footer
  Scenario Outline: UI03 - Footer links are visible
    Then the footer link "<link>" should be visible

    Examples:
      | link               |
      | FAQ                |
      | Order Tracking     |
      | Return Policy      |
      | Shipping Policy    |
      | Contact Us         |
      | About Steve Madden |
      | Privacy Policy     |
      | Terms & Conditions |
      | Store Locator      |

  @footer
  Scenario: UI04 - Footer shows support email and phone
    Then the footer should show the support email and phone number

  # ---------- Images ----------

  @images
  Scenario: UI05 - No broken images on the home page
    When I scroll through the whole page
    Then no more than 0 images should be broken

  @images @a11y
  Scenario: UI06 - Most images have alt text
    When I scroll through the whole page
    Then at least 60 percent of images should have alt text

  # ---------- Text and accessibility ----------

  @a11y
  Scenario: UI07 - No tiny text
    Then no visible text should be smaller than 10 px

  @a11y
  Scenario: UI08 - Page declares language and mobile viewport
    Then the page language attribute should be set
    And the meta viewport tag should be set

  @a11y
  Scenario: UI09 - Keyboard Tab moves focus onto controls
    Then pressing Tab should move focus onto interactive elements

  # ---------- Responsive layout ----------

  @layout @responsive
  Scenario Outline: UI10 - Home page layout at different screen sizes
    When I resize the browser to <width> by <height>
    Then the page should not scroll horizontally
    And the header or logo should be visible
    And I save a screenshot named "home-<width>x<height>"

    Examples:
      | width | height |
      | 1920  | 1080   |
      | 1366  | 768    |
      | 1024  | 768    |
      | 768   | 1024   |
      | 412   | 915    |
      | 390   | 844    |
      | 360   | 640    |

  # ---------- Listing page ----------

  @listing
  Scenario: UI11 - Listing page desktop UI
    When I open the page "collection/women-all"
    And I scroll through the whole page
    Then at least 8 product images should be loaded
    And at least 8 prices should be shown with the rupee symbol
    And no more than 0 images should be broken
    And the page should not scroll horizontally
    And I save a screenshot named "listing-desktop"

  @listing @responsive
  Scenario: UI12 - Listing page mobile UI
    When I resize the browser to 390 by 844
    And I open the page "collection/women-all"
    And I scroll through the whole page
    Then at least 4 product images should be loaded
    And the page should not scroll horizontally
    And I save a screenshot named "listing-mobile"

  # ---------- Product page ----------

  @pdp
  Scenario: UI13 - Product page desktop UI
    When I click WOMEN in the header
    And I open the product "ANDREYA-IN Gold Flats"
    Then the product images should be visible
    And the product name should be shown
    And the product price should start with the rupee symbol
    And the ADD TO CART button should be visible and enabled
    And the page should not scroll horizontally
    And I save a screenshot named "product-desktop"

  @pdp @responsive
  Scenario: UI14 - Product page mobile UI
    When I resize the browser to 390 by 844
    And I open the page "collection/women-all"
    And I open the product "ANDREYA-IN Gold Flats"
    Then the product images should be visible
    And the ADD TO CART button should be visible and enabled
    And the page should not scroll horizontally
    And I save a screenshot named "product-mobile"

  # ---------- Other pages ----------

  @layout
  Scenario: UI15 - Login page UI
    When I click the first link in the header
    Then the login page should show the mobile field, terms checkbox and GET OTP button
    And the page should not scroll horizontally
    And I save a screenshot named "login-page"

  @layout
  Scenario: UI16 - Empty cart page UI
    When I open the cart
    Then the cart should be empty
    And the page should not scroll horizontally
    And I save a screenshot named "cart-empty"