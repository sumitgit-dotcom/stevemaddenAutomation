Feature: Home page links

  Scenario: Print all clickable links on the home page
    Given I open the Steve Madden home page
    When I collect all clickable links
    Then I print the links