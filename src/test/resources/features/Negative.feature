@negative
Feature: Negative scenarios for search, login and other pages

@neg-search
  Scenario Outline: NS01 - Invalid search input is handled gracefully
    Given I open the Steve Madden home page
    When I search for "<term>"
    Then the site should not show an error page
    And no script alert should be present
    And no product prices should be listed for the search
    
    Examples:
      | term                      |
      | zzxqwk98765               |
      | @#$%^&*()                 |
      | '; DROP TABLE users; --   |
      | <script>alert(1)</script> |
      | ' OR 1=1 --               |
      
      @neg-search
  Scenario: NS02 - Empty search does not break the page
    Given I open the Steve Madden home page
    When I search for ""
    Then the site should not show an error page
    
    @neg-search
  Scenario: NS03 - Whitespace only search does not break the page
    Given I open the Steve Madden home page
    When I search for "     "
    Then the site should not show an error page
    
    @neg-search
  Scenario: NS04 - Very long search term does not break the page
    Given I open the Steve Madden home page
    When I search for a term of 500 characters
    Then the site should not show an error page
    
     @neg-login
  Scenario Outline: NL01 - Invalid mobile number does not start OTP
    Given I open the Steve Madden home page
    When I open the login form
    And I enter the mobile number "<mobile>" and submit
    Then no OTP entry box should be shown
    And the user should not be logged in
    
    
     Examples:
      | mobile     |
      |            |
      | 123        |
      | 98765      |
      | abcdefghij |
      | 12345abcde |

      
      
      @neg-other
  Scenario: NO01 - Unknown page shows a not found page
    When I open the path "/this-page-does-not-exist-12345"
    Then the site should not show a server error
    And the page should indicate that it was not found
    
    
    @neg-other
  Scenario: NO02 - Unknown product id shows a handled page
    When I open the path "/product/no-such-product-00000000"
    Then the site should not show a server error
    
    
    @neg-other
  Scenario: NO03 - Product page with invalid size does not crash
    When I open the path "/product/steve-madden-goldie-eau-de-parfum-30ml-96264649?size=ZZZ"
    Then the site should not show a server error