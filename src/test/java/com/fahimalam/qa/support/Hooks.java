package com.fahimalam.qa.support;

import com.fahimalam.qa.reports.ExtentManager;
import com.fahimalam.qa.utils.ScreenshotUtil;
import io.cucumber.java.Status;
import java.nio.file.Path;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;

public class Hooks {

    @Before(order = 0)
    public void startReport(Scenario scenario) {
        ExtentManager.startTest(scenario.getName(), scenario.getUri().toString());
    }

    @After(order = 100)
    public void screenshotOnFailure(Scenario scenario) {
        WebDriver d = DriverFactory.current();
        if (scenario.isFailed()) {
            if (d != null) {
                try {
                    Path screenshot = ScreenshotUtil.capture(d, scenario.getName());
                    if (screenshot != null) {
                        scenario.attach(java.nio.file.Files.readAllBytes(screenshot), "image/png", "failure");
                        if (ExtentManager.currentTest() != null) {
                            ExtentManager.currentTest().addScreenCaptureFromPath(screenshot.toString());
                        }
                    }
                } catch (Exception exception) {
                    if (ExtentManager.currentTest() != null) {
                        ExtentManager.currentTest().warning("Failed to capture screenshot: " + exception.getMessage());
                    }
                }
            }
                    Throwable failure = CucumberFailureCollector.failureFor(scenario.getId());
                ExtentManager.fail(failure == null
                    ? new AssertionError("Scenario failed: " + scenario.getName())
                    : failure);
                    CucumberFailureCollector.clear(scenario.getId());
        } else if (scenario.getStatus() == Status.PASSED) {
            ExtentManager.pass("Scenario passed");
        } else {
            ExtentManager.skip("Scenario status: " + scenario.getStatus());
        }
    }

    @After(order = 0)
    public void tearDown() {
        DriverFactory.quit();
    }
}
