package com.demo.selenium.base;

import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import com.demo.servlet.PackageServlet;
import jakarta.servlet.Servlet;
import org.apache.catalina.Context;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;

import java.io.File;
import java.nio.file.Files;

/**
 * Cung cấp URL gốc cho test Selenium.
 *
 * Mặc định khởi động một Tomcat nhúng ngay trong JVM của test, trên cổng ngẫu nhiên, để test gọi được
 * DataStore.reset() và không đụng cổng 8080. Nếu truyền -DbaseUrl=http://localhost:8080 thì dùng
 * AppServer đang chạy sẵn (cách CI làm); khi đó dữ liệu test phải tự sinh để không trùng giữa các lần chạy.
 */
public final class EmbeddedServer {

    private static Tomcat tomcat;
    private static String baseUrl;

    private EmbeddedServer() {
    }

    public static synchronized void start() throws Exception {
        if (baseUrl != null) {
            return;
        }
        String external = System.getProperty("baseUrl");
        if (external != null && !external.isBlank()) {
            baseUrl = external.replaceAll("/+$", "");
            return;
        }

        Tomcat server = new Tomcat();
        server.setBaseDir(Files.createTempDirectory("selenium-tomcat").toString());
        server.setPort(0);
        server.getConnector();

        Context ctx = server.addWebapp("", new File("src/main/webapp").getAbsolutePath());
        // Jasper cần classpath của test để biên dịch JSP khi chạy dưới Surefire
        ((StandardContext) ctx).setParentClassLoader(EmbeddedServer.class.getClassLoader());

        register(ctx, "login", new LoginServlet(), "/login");
        register(ctx, "register", new RegisterServlet(), "/register");
        register(ctx, "logout", new LogoutServlet(), "/logout");
        register(ctx, "packages", new PackageServlet(), "/packages");

        server.start();
        tomcat = server;
        baseUrl = "http://localhost:" + server.getConnector().getLocalPort();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.stop();
                server.destroy();
            } catch (Exception ignored) {
                // JVM đang tắt
            }
        }));
    }

    private static void register(Context ctx, String name, Servlet servlet, String pattern) {
        Tomcat.addServlet(ctx, name, servlet);
        ctx.addServletMappingDecoded(pattern, name);
    }

    public static String baseUrl() {
        return baseUrl;
    }

    /** true khi server chạy trong cùng JVM với test (có thể reset DataStore). */
    public static boolean isEmbedded() {
        return tomcat != null;
    }
}
