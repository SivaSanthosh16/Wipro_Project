package com.fahimalam.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class CartPage extends BasePage {

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean hasItem(String name) {
        wait.until(d -> d.getCurrentUrl().contains("/cart.html"));
        return wait.until(d -> d.findElements(By.cssSelector(".cart_item .inventory_item_name"))
            .stream()
            .anyMatch(item -> name.equals(item.getText())));
    }

    public int itemCount() {
        return driver.findElements(By.className("cart_item")).size();
    }

    public void removeItem(String name) {
        String id = name.toLowerCase().replaceAll("\\s+", "-");
        By removeLocator = By.cssSelector("[data-test='remove-" + id + "']");
        WebElement removeButton = wait.until(ExpectedConditions.elementToBeClickable(removeLocator));

        removeButton.click();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d ->
                    d.findElements(By.className("cart_item")).stream()
                            .noneMatch(item -> name.equals(item.findElement(By.className("inventory_item_name")).getText())));
        } catch (TimeoutException exception) {
            WebElement retryButton = wait.until(ExpectedConditions.presenceOfElementLocated(removeLocator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click()", retryButton);
        }

        wait.until(d -> d.findElements(By.className("cart_item")).stream()
                .noneMatch(item -> name.equals(item.findElement(By.className("inventory_item_name")).getText())));
        }
}
