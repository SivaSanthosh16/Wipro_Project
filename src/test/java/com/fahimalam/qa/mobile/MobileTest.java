package com.fahimalam.qa.mobile;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class MobileTest extends MobileBaseTest {

    @Test(description = "Launch the configured Android app and inspect its first screen")
    public void applicationLaunchesAndShowsAccessibleUi() {
        MobileLoginPage page = new MobileLoginPage(driver);

        assertThat(page.isApplicationVisible()).isTrue();
        page.focusLoginFieldWhenPresent();
        assertThat(page.showsLoginOrHomeControls()).isTrue();
    }
}