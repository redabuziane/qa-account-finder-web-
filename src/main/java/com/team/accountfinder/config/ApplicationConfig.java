package com.team.accountfinder.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.prefs.Preferences;

public class ApplicationConfig {
	
	private static final String DARK_MODE_KEY ="darkMode";
    private static final String EXCEL_FILE_PATH_KEY = "excelFilePath";
    private static final String LAST_REFRESH_KEY = "lastSuccessfulRefresh";
    public void saveDarkMode(boolean enabled) {

        preferences.putBoolean(
                DARK_MODE_KEY,
                enabled
        );
    }

    public boolean isDarkModeEnabled() {

        return preferences.getBoolean(
                DARK_MODE_KEY,
                false
        );
    }
    private final Preferences preferences;

    public ApplicationConfig() {
        preferences = Preferences.userNodeForPackage(
                ApplicationConfig.class
        );
    }

    /**
     * Saves the selected Excel file path.
     */
    public void saveExcelFilePath(Path path) {

        if (path == null) {
            clearExcelFilePath();
            return;
        }

        preferences.put(
                EXCEL_FILE_PATH_KEY,
                path.toAbsolutePath().normalize().toString()
        );
    }

    /**
     * Returns the previously selected Excel file path.
     */
    public Optional<Path> getExcelFilePath() {

        String savedPath = preferences.get(
                EXCEL_FILE_PATH_KEY,
                ""
        );

        if (savedPath == null || savedPath.isBlank()) {
            return Optional.empty();
        }

        return Optional.of(
                Paths.get(savedPath)
        );
    }

    /**
     * Checks whether the saved Excel file exists
     * and is readable.
     */
    public boolean hasValidExcelFile() {

        Optional<Path> path = getExcelFilePath();

        if (path.isEmpty()) {
            return false;
        }

        return Files.exists(path.get())
                && Files.isRegularFile(path.get())
                && Files.isReadable(path.get());
    }

    /**
     * Removes the configured Excel path.
     */
    public void clearExcelFilePath() {

        preferences.remove(EXCEL_FILE_PATH_KEY);
    }

    /**
     * Stores the date/time of the last successful
     * Excel refresh.
     */
    public void saveLastSuccessfulRefresh(
            LocalDateTime refreshDateTime) {

        if (refreshDateTime == null) {
            preferences.remove(LAST_REFRESH_KEY);
            return;
        }

        preferences.put(
                LAST_REFRESH_KEY,
                refreshDateTime.toString()
        );
    }

    /**
     * Returns the last successful Excel refresh.
     */
    public Optional<LocalDateTime> getLastSuccessfulRefresh() {

        String value = preferences.get(
                LAST_REFRESH_KEY,
                ""
        );

        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        try {
            return Optional.of(
                    LocalDateTime.parse(value)
            );

        } catch (Exception exception) {

            return Optional.empty();
        }
    }
}