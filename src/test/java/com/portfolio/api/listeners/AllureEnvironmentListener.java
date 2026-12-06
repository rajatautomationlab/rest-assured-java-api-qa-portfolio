package com.portfolio.api.listeners;

import io.qameta.allure.util.PropertiesUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IExecutionListener;
import org.testng.IConfigurationListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public final class AllureEnvironmentListener implements IExecutionListener, ITestListener, IConfigurationListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(AllureEnvironmentListener.class);
    private static final Pattern TEST_ID = Pattern.compile("^TC_API_\\d{3}\\b");
    private long executionStarted;

    @Override
    public void onExecutionStart() {
        executionStarted = System.nanoTime();
        LOGGER.info("event=test_execution_started execution_type={}", executionType());
        Properties environment = new Properties();
        environment.setProperty("Application", "Restful Booker API");
        environment.setProperty("Operating system", System.getProperty("os.name"));
        environment.setProperty("Java version", System.getProperty("java.version"));
        environment.setProperty("Java architecture", System.getProperty("os.arch"));
        environment.setProperty("Execution type", executionType());

        String resultsDirectory = PropertiesUtils.loadAllureProperties()
                .getProperty("allure.results.directory", "allure-results");

        try {
            Path directory = Files.createDirectories(Path.of(resultsDirectory));
            try (OutputStream output = Files.newOutputStream(directory.resolve("environment.properties"))) {
                environment.store(output, "Allure environment information");
            }
            copyCategories(directory);
        } catch (IOException | InvalidPathException exception) {
            LOGGER.warn("event=allure_metadata_failed exception_type={}",
                    exception.getClass().getSimpleName());
        }
    }

    @Override
    public void onExecutionFinish() {
        LOGGER.info("event=test_execution_finished duration_ms={}",
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - executionStarted));
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOGGER.debug("event=test_started test={} case_id={} argument_count={}",
                methodName(result), testId(result), result.getParameters().length);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        logResult(result, "passed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        logResult(result, "skipped");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        logFailure(result, "test_failed");
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {
        logFailure(result, "test_configuration_failed");
    }

    private static void logResult(ITestResult result, String status) {
        LOGGER.info("event=test_finished test={} case_id={} status={} duration_ms={} argument_count={}",
                methodName(result), testId(result), status, duration(result), result.getParameters().length);
    }

    private static void logFailure(ITestResult result, String event) {
        Throwable failure = result.getThrowable();
        LOGGER.warn("event={} test={} case_id={} duration_ms={} argument_count={} exception_type={} suppressed_count={}",
                event, methodName(result), testId(result), duration(result), result.getParameters().length,
                failure == null ? "unknown" : failure.getClass().getSimpleName(),
                failure == null ? 0 : failure.getSuppressed().length);
    }

    private static String methodName(ITestResult result) {
        return result.getMethod().getQualifiedName();
    }

    private static String testId(ITestResult result) {
        String description = result.getMethod().getDescription();
        var match = TEST_ID.matcher(description == null ? "" : description);
        return match.find() ? match.group() : "-";
    }

    private static long duration(ITestResult result) {
        return result.getEndMillis() - result.getStartMillis();
    }

    private static void copyCategories(Path directory) throws IOException {
        try (InputStream categories = AllureEnvironmentListener.class
                .getResourceAsStream("/allure/categories.json")) {
            if (categories == null) {
                throw new IOException("Allure categories resource is missing");
            }
            Files.copy(categories, directory.resolve("categories.json"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String executionType() {
        if (Boolean.parseBoolean(System.getenv("GITHUB_ACTIONS"))) {
            return "GitHub Actions";
        }
        if (Boolean.parseBoolean(System.getenv("CI"))) {
            return "CI";
        }
        return "Local";
    }
}
