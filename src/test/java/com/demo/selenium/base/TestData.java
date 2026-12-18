package com.demo.selenium.base;

import java.util.concurrent.atomic.AtomicInteger;

/** Sinh dữ liệu test không trùng giữa các lần chạy, theo quy ước của đề (username có timestamp, mã PK-<6 số cuối>). */
public final class TestData {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestData() {
    }

    /** ^[a-zA-Z0-9_]{3,20}$ : "u" + 13 chữ số timestamp + 1-2 chữ số đếm = tối đa 16 ký tự. */
    public static String username() {
        return "u" + System.currentTimeMillis() + COUNTER.incrementAndGet() % 100;
    }

    public static String emailOf(String username) {
        return username + "@petspa.vn";
    }

    /** ^[A-Z0-9-]{3,15}$ : "PK-" + 6 số cuối của timestamp (cộng bộ đếm để hai lần gọi cùng mili giây vẫn khác nhau). */
    public static String packageCode() {
        long suffix = (System.currentTimeMillis() + COUNTER.incrementAndGet()) % 1_000_000;
        return String.format("PK-%06d", suffix);
    }
}
