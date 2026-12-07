package com.fahimalam.qa.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class MobileBaseTest {

    protected AndroidDriver driver;

    @BeforeMethod
    public void startMobileSession() {
        driver = MobileDriver.start();
    }

    @AfterMethod(alwaysRun = true)
    public void stopMobileSession() {
        MobileDriver.stop();
    }
}