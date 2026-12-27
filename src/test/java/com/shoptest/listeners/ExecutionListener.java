package com.shoptest.listeners;

import com.shoptest.config.Config;
import com.shoptest.dataproviders.TestData;
import com.shoptest.demo.DemoServer;
import com.shoptest.drivers.DriverFactory;
import com.shoptest.utilities.Screenshots;
import io.qameta.allure.Allure;
import org.openqa.selenium.HasCapabilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IAlterSuiteListener;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestResult;
import org.testng.xml.XmlSuite;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public final class ExecutionListener implements IAlterSuiteListener, ISuiteListener, IInvokedMethodListener {
    private static final Logger LOG = LoggerFactory.getLogger(ExecutionListener.class);

    @Override
    public void alter(List<XmlSuite> suites) {
        int workers = Integer.parseInt(Config.get("threads"));
        if (workers < 1) throw new IllegalArgumentException("threads must be positive");
        for (XmlSuite suite : suites) {
            suite.setThreadCount(workers);
            suite.setParallel(workers == 1 ? XmlSuite.ParallelMode.NONE : XmlSuite.ParallelMode.METHODS);
        }
    }

    @Override
    public void onStart(ISuite suite) {
        String env = suite.getXmlSuite().getParameters().getOrDefault("target", Config.get("env"));
        try {
            String base = switch (env) {
                case "local" -> {
                    var demo = new DemoServer();
                    suite.setAttribute("demo", demo);
                    yield demo.url();
                }
                case "sauce" -> "https://www.saucedemo.com/";
                default -> throw new IllegalArgumentException("env must be sauce or local");
            };
            suite.setAttribute("base", base);
            suite.setAttribute("environment", env);
            LOG.info("Starting {} on {} at {} with {} worker(s)", suite.getName(), Config.get("browser"),
                    base, suite.getXmlSuite().getThreadCount());
            var props = new Properties();
            props.setProperty("Target", env);
            props.setProperty("Browser", Config.get("browser"));
            props.setProperty("Headless", Config.get("headless"));
            props.setProperty("OS", System.getProperty("os.name"));
            props.setProperty("Java", System.getProperty("java.version"));
            Path results = Files.createDirectories(Path.of("target/allure-results"));
            try (var file = Files.newOutputStream(results.resolve("environment.properties"))) {
                props.store(file, "ShopTest");
            }
        } catch (IOException e) {
            onFinish(suite);
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        if (suite.getAttribute("demo") instanceof DemoServer server) server.close();
    }

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod() || !DriverFactory.active()) return;
        String description = result.getMethod().getDescription();
        Object row = result.getParameters().length == 0 ? null : result.getParameters()[0];
        String title = switch (row) {
            case TestData.Login login -> login.id() + " " + login.scenario();
            case TestData.Address address -> address.id() + " " + address.scenario();
            case null, default -> description;
        };
        String id = title.split(" ", 2)[0];
        result.setAttribute("id", id);
        var capabilities = ((HasCapabilities) DriverFactory.get()).getCapabilities();
        String browser = capabilities.getBrowserName() + " " + capabilities.getBrowserVersion();
        String env = result.getTestContext().getSuite().getAttribute("environment").toString();
        Allure.getLifecycle().updateTestCase(test -> test.setName(title).setDescription(description));
        Allure.label("caseId", id);
        Allure.label("feature", result.getTestClass().getRealClass().getSimpleName());
        Allure.parameter("Browser", browser);
        Allure.parameter("Target", env);
        LOG.info("{} on {} ({})", title, browser, env);
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!DriverFactory.active()) return;
        boolean failed = result.getStatus() == ITestResult.FAILURE;
        if (!method.isTestMethod() && !failed) return;
        String id = result.getAttribute("id") == null ? result.getName() : result.getAttribute("id").toString();
        if (failed) LOG.error("Failure in " + id, result.getThrowable());
        if (failed || Config.flag("evidence")) {
            String label = failed ? "failure" : "end";
            try {
                byte[] png = Screenshots.save(DriverFactory.get(), id + "-" + label);
                Allure.addAttachment(label + " screen", "image/png", new ByteArrayInputStream(png), ".png");
            } catch (IOException | RuntimeException e) {
                LOG.warn("Cannot capture browser evidence for {}", id, e);
            }
        }
    }
}
