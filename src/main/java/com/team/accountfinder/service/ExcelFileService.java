package com.team.accountfinder.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.team.accountfinder.exception.AccountRepositoryException;

public class ExcelFileService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ExcelFileService.class);

    private static final String RESOURCE_PATH =
            "/data/accounts.xlsx";

    private static final String APP_FOLDER =
            "QAAccountFinder";

    private static final String DATA_FOLDER =
            "data";

    private static final String FILE_NAME =
            "accounts.xlsx";

    /**
     * Returns the writable Excel workbook used by the application.
     *
     * On first start, the workbook bundled with the application
     * is copied to the user's application-data directory.
     */
    public Path getAccountFile() {

        Path accountFile = getApplicationDataFile();

        if (!Files.exists(accountFile)) {
            createApplicationDataCopy(accountFile);
        }

        validateFile(accountFile);

        return accountFile;
    }

    private Path getApplicationDataFile() {

        String localAppData =
                System.getenv("LOCALAPPDATA");

        Path baseDirectory;

        if (localAppData != null
                && !localAppData.isBlank()) {

            baseDirectory =
                    Path.of(localAppData);

        } else {

            baseDirectory =
                    Path.of(
                            System.getProperty("user.home"),
                            ".qa-account-finder"
                    );
        }

        return baseDirectory
                .resolve(APP_FOLDER)
                .resolve(DATA_FOLDER)
                .resolve(FILE_NAME);
    }

    private void createApplicationDataCopy(
            Path destination) {

        LOGGER.info(
                "Creating initial application account data file"
        );

        try {

            Files.createDirectories(
                    destination.getParent()
            );

            try (InputStream inputStream =
                         ExcelFileService.class
                                 .getResourceAsStream(
                                         RESOURCE_PATH
                                 )) {

                if (inputStream == null) {

                    throw new AccountRepositoryException(
                            "The built-in account data file "
                            + "could not be found."
                    );
                }

                Files.copy(
                        inputStream,
                        destination,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            LOGGER.info(
                    "Initial account data file created successfully"
            );

        } catch (AccountRepositoryException exception) {

            throw exception;

        } catch (IOException exception) {

            LOGGER.error(
                    "Unable to create application account data file",
                    exception
            );

            throw new AccountRepositoryException(
                    "The application could not prepare "
                    + "the account data file.",
                    exception
            );
        }
    }

    private void validateFile(
            Path accountFile) {

        if (!Files.exists(accountFile)) {

            throw new AccountRepositoryException(
                    "The account data file could not be found."
            );
        }

        if (!Files.isRegularFile(accountFile)) {

            throw new AccountRepositoryException(
                    "The account data path is not a valid file."
            );
        }

        if (!Files.isReadable(accountFile)) {

            throw new AccountRepositoryException(
                    "The account data file cannot be read."
            );
        }
    }
}