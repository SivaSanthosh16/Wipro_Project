package com.fahimalam.qa.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ExtentManager {

    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();
    private static ExtentReports reports;

    private ExtentManager() {
    }

    public static synchronized ExtentTest startTest(String name, String description) {
        if (reports == null) {
            try {
                Files.createDirectories(Path.of("target", "reports"));
            } catch (IOException exception) {
                throw new IllegalStateException("Unable to create report directory", exception);
            }
            ExtentSparkReporter reporter = new ExtentSparkReporter("target/reports/extent-report.html");
            reporter.config().setDocumentTitle("Automation Test Report");
            reporter.config().setReportName("UI, API and Mobile Test Results");
            reporter.config().setTheme(Theme.STANDARD);
            reports = new ExtentReports();
            reports.attachReporter(reporter);
        }
        ExtentTest test = reports.createTest(name, description == null ? "" : description);
        CURRENT_TEST.set(test);
        return test;
    }

    public static ExtentTest currentTest() {
        return CURRENT_TEST.get();
    }

    public static void pass(String details) {
        if (CURRENT_TEST.get() != null) {
            CURRENT_TEST.get().pass(details);
        }
        CURRENT_TEST.remove();
    }

    public static void fail(Throwable error) {
        if (CURRENT_TEST.get() != null) {
            CURRENT_TEST.get().fail(error);
        }
        CURRENT_TEST.remove();
    }

    public static void skip(String reason) {
        if (CURRENT_TEST.get() != null) {
            CURRENT_TEST.get().skip(reason);
        }
        CURRENT_TEST.remove();
    }

    public static synchronized void flush() {
        if (reports != null) {
            reports.flush();
        }
    }
}