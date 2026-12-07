package com.fahimalam.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {

    private static final By FIRST_NAME = By.cssSelector("[data-test='firstName']");
    private static final By LAST_NAME = By.cssSelector("[data-test='lastName']");
    private static final By POSTAL_CODE = By.cssSelector("[data-test='postalCode']");
    private static final By CONTINUE = By.cssSelector("[data-test='continue']");
    private static final By FINISH = By.cssSelector("[data-test='finish']");
    private static final By COMPLETE_HEADER = By.className("complete-header");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public void enterInformation(String firstName, String lastName, String postalCode) {
        visible(FIRST_NAME).sendKeys(firstName);
        visible(LAST_NAME).sendKeys(lastName);
        visible(POSTAL_CODE).sendKeys(postalCode);
        clickable(CONTINUE).click();
    }

    public void finishOrder() {
        clickable(FINISH).click();
    }

    public boolean isOrderComplete() {
        return "Thank you for your order!".equals(visible(COMPLETE_HEADER).getText());
    }
}