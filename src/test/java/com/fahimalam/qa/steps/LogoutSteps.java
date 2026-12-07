package com.fahimalam.qa.steps;

import com.fahimalam.qa.pages.InventoryPage;
import com.fahimalam.qa.pages.LoginPage;
import com.fahimalam.qa.support.DriverFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

public class LogoutSteps {

    @When("I log out")
    public void iLogOut() {
        new InventoryPage(DriverFactory.get()).logout();
    }

    @Then("I am returned to the login page")
    public void iAmReturnedToTheLoginPage() {
        assertThat(new LoginPage(DriverFactory.get()).isLoaded()).isTrue();
    }
}