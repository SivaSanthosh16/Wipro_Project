package com.fahimalam.qa.steps;

import com.fahimalam.qa.pages.InventoryPage;
import com.fahimalam.qa.support.DriverFactory;
import io.cucumber.java.en.Then;

import static org.assertj.core.api.Assertions.assertThat;

public class InventorySteps {

    private InventoryPage inventory() {
        return new InventoryPage(DriverFactory.get());
    }

    @Then("the inventory contains at least {int} products")
    public void inventoryContainsAtLeastProducts(int expected) {
        assertThat(inventory().productCount()).isGreaterThanOrEqualTo(expected);
    }

    @Then("the product {string} is listed")
    public void productIsListed(String productName) {
        assertThat(inventory().hasProduct(productName)).isTrue();
    }
}