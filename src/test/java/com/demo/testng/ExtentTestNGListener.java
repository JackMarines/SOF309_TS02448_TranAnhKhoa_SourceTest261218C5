package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Listener ghi kết quả TestNG vào Extent Report: target/extent-reports/testng-report.html.
 * Được gắn qua @Listeners ở BaseServletTestNG nên vẫn hoạt động khi lọc group (-Dgroups=smoke).
 */
public class ExtentTestNGListener implements ITestListener {

    private static final String REPORT_PATH = "target/extent-reports/testng-report.html";
    private static ExtentReports extent;
    private static final Map<ITestResult, ExtentTest> TESTS = new ConcurrentHashMap<>();

    private static synchronized ExtentReports extent() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setDocumentTitle("Pet Spa Mini - TestNG Report");
            spark.config().setReportName("Pet Spa Mini - Servlet Tests (TestNG + Mockito)");
            spark.config().setEncoding("utf-8");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("Groups", System.getProperty("groups", "(tất cả)"));
        }
        return extent;
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getDescription();
        if (name == null || name.isEmpty()) {
            name = result.getMethod().getMethodName();
        }
        Object[] params = result.getParameters();
        if (params != null && params.length > 0 && params[0] instanceof String label) {
            name += " | " + label;
        }
        ExtentTest test = extent().createTest(name);
        test.assignCategory(result.getMethod().getGroups());
        TESTS.put(result, test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = TESTS.get(result);
        if (test != null) {
            test.pass("PASS");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TESTS.get(result);
        if (test != null) {
            test.fail(result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = TESTS.get(result);
        if (test != null) {
            test.skip("SKIPPED: " + Arrays.toString(result.getParameters()));
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        extent().flush();
    }
}
