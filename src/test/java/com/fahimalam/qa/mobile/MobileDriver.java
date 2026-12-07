package com.fahimalam.qa.mobile;

import com.fahimalam.qa.config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public final class MobileDriver {

    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private MobileDriver() {
    }

    public static AndroidDriver start() {
        AndroidDriver driver = DRIVER.get();
        if (driver != null) {
            return driver;
        }

        String appPath = Config.get("android.app.path");
        if (appPath.isBlank()) {
            throw new IllegalStateException("Set android.app.path or ANDROID_APP_PATH to an existing APK before running mobile tests");
        }
        Path apk = Path.of(appPath).toAbsolutePath();
        if (!Files.isRegularFile(apk)) {
            throw new IllegalStateException("Android APK does not exist: " + apk);
        }

        try {
            UiAutomator2Options options = new UiAutomator2Options()
                    .setDeviceName(Config.get("android.device.name", "Android Emulator"))
                    .setAutomationName("UiAutomator2")
                    .setApp(apk.toString());
            driver = new AndroidDriver(
                    URI.create(Config.get("appium.server.url", "http://127.0.0.1:4723")).toURL(),
                    options);
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            DRIVER.set(driver);
            return driver;
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to start Android session. Check Appium URL, emulator/device, and UiAutomator2 installation.", exception);
        }
    }

    public static AndroidDriver current() {
        return DRIVER.get();
    }

    public static void stop() {
        AndroidDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVER.remove();
        }
    }
}