package com.demo.selenium.base;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Chạy sau thân test và trước @AfterEach (lúc này driver còn sống): chụp ảnh kết quả
 * và ghi PASS/FAIL vào Extent Report.
 */
public class ScreenshotExtension implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Object instance = context.getRequiredTestInstance();
        if (instance instanceof SeleniumBase base) {
            base.reportResult(context.getExecutionException().orElse(null));
        }
    }
}
