package com.demo.selenium.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/** Một ExtentReports cho cả lần chạy Selenium: target/extent-reports/selenium-report.html (ảnh nhúng dạng base64). */
public final class ExtentManager {

    private static final String REPORT_PATH = "target/extent-reports/selenium-report.html";
    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports get() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setDocumentTitle("Pet Spa Mini - Selenium Report");
            spark.config().setReportName("Pet Spa Mini - Selenium E2E (Register / Login / Packages)");
            spark.config().setEncoding("utf-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Browser", "Chrome");
            extent.setSystemInfo("Headless", String.valueOf(Boolean.getBoolean("headless")));
            extent.setSystemInfo("Server", EmbeddedServer.isEmbedded() ? "Tomcat nhúng (cùng JVM)" : EmbeddedServer.baseUrl());
            extent.setSystemInfo("Java", System.getProperty("java.version"));

            Runtime.getRuntime().addShutdownHook(new Thread(extent::flush));
        }
        return extent;
    }
}
