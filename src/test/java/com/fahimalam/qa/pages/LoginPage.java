package com.fahimalam.qa.pages;

import com.fahimalam.qa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.cssSelector("[data-test='username']");
    private static final By PASSWORD = By.cssSelector("[data-test='password']");
    private static final By SUBMIT = By.cssSelector("[data-test='login-button']");
    private static final By ERROR = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(Config.get("app.url", "https://www.saucedemo.com/"));
        return this;
    }

    public boolean isLoaded() {
        return visible(USERNAME).isDisplayed();
    }

    public void loginAs(String user, String pass) {
        if (user != null) visible(USERNAME).sendKeys(user);
        if (pass != null) visible(PASSWORD).sendKeys(pass);
        clickable(SUBMIT).click();
    }

    public String errorText() {
        return visible(ERROR).getText();
    }
}
