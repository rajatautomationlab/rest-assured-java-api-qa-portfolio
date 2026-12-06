package com.portfolio.api.listeners;

import io.qameta.allure.util.PropertiesUtils;
import org.testng.IExecutionListener;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Properties;

public final class AllureEnvironmentListener implements IExecutionListener {

    private static final System.Logger LOGGER =
            System.getLogger(AllureEnvironmentListener.class.getName());

    @Override
    public void onExecutionStart() {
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
        } catch (IOException | InvalidPathException exception) {
            LOGGER.log(System.Logger.Level.WARNING,
                    "Could not write Allure environment information ({0}).",
                    exception.getClass().getSimpleName());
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
