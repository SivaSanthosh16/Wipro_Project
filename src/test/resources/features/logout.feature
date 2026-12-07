@logout @ui
Feature: Logout

  Background:
    Given I am on the login page
    When I sign in as "standard_user" with password "secret_sauce"
    Then I see the inventory page

  Scenario: A user can log out
    When I log out
    Then I am returned to the login page