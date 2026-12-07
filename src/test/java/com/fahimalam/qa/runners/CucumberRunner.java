package com.fahimalam.qa.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.fahimalam.qa.steps", "com.fahimalam.qa.support"},
        plugin = {"pretty", "html:target/reports/cucumber.html", "json:target/reports/cucumber.json",
                "com.fahimalam.qa.support.CucumberFailureCollector"}
)
public class CucumberRunner extends AbstractTestNGCucumberTests {
}
