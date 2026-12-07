Feature: Header login with mobile number

  Scenario: Enter mobile number and accept terms
    Given I open the Steve Madden home page
    When I click the first link in the header
    And I enter mobile number "8871220199"
    And I accept the terms and privacy checkbox
   And I click the GET OTP button
    Then I wait for the OTP element to appear
    And I print the result