@inventory @ui
Feature: Inventory

  Background:
    Given I am on the login page
    When I sign in as "standard_user" with password "secret_sauce"
    Then I see the inventory page

  Scenario: Product listing is visible
    Then the inventory contains at least 1 products
    And the product "Sauce Labs Backpack" is listed