package com.fahimalam.qa.reports;

import org.testng.IExecutionListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ReportListener implements IExecutionListener, ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        if (!isCucumber(result)) {
            ExtentManager.startTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (!isCucumber(result)) {
            ExtentManager.pass("Test passed");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (!isCucumber(result)) {
            ExtentManager.fail(result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (!isCucumber(result)) {
            ExtentManager.startTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
            ExtentManager.skip(result.getThrowable() == null ? "Test skipped" : result.getThrowable().getMessage());
        }
    }

    @Override
    public void onExecutionFinish() {
        ExtentManager.flush();
    }

    private boolean isCucumber(ITestResult result) {
        return result.getTestClass().getName().equals("com.fahimalam.qa.runners.CucumberRunner");
    }
}