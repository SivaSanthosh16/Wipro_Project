package com.fahimalam.qa.support;

import com.fahimalam.qa.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/** Thread-local WebDriver supplier so parallel scenarios stay isolated. */
public final class DriverFactory {

    private static final Logger LOGGER = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    public static WebDriver get() {
        WebDriver d = DRIVER.get();
        if (d == null) {
            d = build();
            d.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
            d.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            DRIVER.set(d);
        }
        return d;
    }

    public static WebDriver current() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver d = DRIVER.get();
        if (d != null) {
            LOGGER.info("Closing WebDriver session");
            d.quit();
            DRIVER.remove();
        }
    }

    private static WebDriver build() {
        String browser = Config.get("browser", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(Config.get("headless", "true"));
        LOGGER.info("Starting {} WebDriver (headless={})", browser, headless);

        return switch (browser) {
            case "firefox" -> {
                FirefoxOptions opts = new FirefoxOptions();
                if (headless) opts.addArguments("-headless");
                yield new FirefoxDriver(opts);
            }
            default -> {
                if (!"chrome".equals(browser)) {
                    throw new IllegalArgumentException("Unsupported browser: " + browser);
                }
                ChromeOptions opts = new ChromeOptions();
                opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,900");
                if (headless) opts.addArguments("--headless=new");
                yield new ChromeDriver(opts);
            }
        };
    }
}
