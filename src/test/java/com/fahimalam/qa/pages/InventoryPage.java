package com.fahimalam.qa.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class InventoryPage extends BasePage {

    private static final By TITLE = By.className("title");
    private static final By CART_LINK = By.className("shopping_cart_link");
    private static final By CART_BADGE = By.className("shopping_cart_badge");
    private static final By PRODUCT_CARDS = By.className("inventory_item");
    private static final By PRODUCT_NAMES = By.className("inventory_item_name");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return "Products".equals(visible(TITLE).getText());
    }

    public void addItemToCart(String itemName) {
        WebElement itemCard = wait.until(d -> d.findElements(PRODUCT_CARDS).stream()
                .filter(card -> itemName.equals(card.findElement(PRODUCT_NAMES).getText()))
                .findFirst()
                .orElse(null));
        WebElement addButton = wait.until(d -> {
            WebElement button = itemCard.findElement(By.cssSelector("button"));
            return "Add to cart".equals(button.getText()) ? button : null;
        });

        try {
            addButton.click();
        } catch (RuntimeException exception) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click()", addButton);
        }

        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                WebElement currentCard = d.findElements(PRODUCT_CARDS).stream()
                        .filter(card -> itemName.equals(card.findElement(PRODUCT_NAMES).getText()))
                        .findFirst()
                        .orElseThrow();
                return "Remove".equals(currentCard.findElement(By.cssSelector("button")).getText());
            });
        } catch (TimeoutException exception) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click()", addButton);
            wait.until(d -> d.findElements(PRODUCT_CARDS).stream()
                    .filter(card -> itemName.equals(card.findElement(PRODUCT_NAMES).getText()))
                    .anyMatch(card -> "Remove".equals(card.findElement(By.cssSelector("button")).getText())));
        }
    }

    public int productCount() {
        return wait.until(d -> d.findElements(PRODUCT_CARDS).size());
    }

    public boolean hasProduct(String name) {
        return driver.findElements(PRODUCT_NAMES).stream().anyMatch(product -> name.equals(product.getText()));
    }

    public void logout() {
        clickable(MENU_BUTTON).click();
        WebElement logoutLink = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.presenceOfElementLocated(LOGOUT_LINK));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", logoutLink);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                d.getCurrentUrl().equals("https://www.saucedemo.com/")
                        || d.getCurrentUrl().equals("https://www.saucedemo.com")
                        || d.findElements(By.cssSelector("[data-test='username']")).size() > 0);
        visible(By.cssSelector("[data-test='username']"));
    }

    public int cartCount() {
        // Short wait so the badge has time to appear after an add — but a missing badge
        // (empty cart) shouldn't block the test for the full implicit-wait window.
        try {
            String text = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.visibilityOfElementLocated(CART_BADGE))
                    .getText();
            return Integer.parseInt(text);
        } catch (TimeoutException | NoSuchElementException e) {
            return 0;
        }
    }

    public void openCart() {
        WebElement cartLink = clickable(CART_LINK);
        cartLink.click();
        if (!driver.getCurrentUrl().contains("/cart.html")) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click()", cartLink);
        }
        wait.until(d -> d.getCurrentUrl().contains("/cart.html"));
    }
}
