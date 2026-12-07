package com.fahimalam.qa.mobile;

import com.fahimalam.qa.config.Config;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class MobileLoginPage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public MobileLoginPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("wait.seconds", 20)));
    }

    public boolean isApplicationVisible() {
        return wait.until(activeDriver -> {
            String activity = driver.currentActivity();
            return activity != null && !activity.isBlank() && !driver.getPageSource().isBlank();
        });
    }

    public boolean focusLoginFieldWhenPresent() {
        List<WebElement> fields = driver.findElements(AppiumBy.className("android.widget.EditText"));
        if (fields.isEmpty()) {
            return false;
        }
        fields.get(0).click();
        fields.get(0).sendKeys(testUsername());
        return true;
    }

    public boolean showsLoginOrHomeControls() {
        return !driver.findElements(AppiumBy.className("android.widget.EditText")).isEmpty()
                || !driver.findElements(AppiumBy.className("android.widget.Button")).isEmpty()
                || !driver.findElements(AppiumBy.className("android.widget.TextView")).isEmpty();
    }

    public String testUsername() {
        return Config.get("mobile.test.username", "automation");
    }
}