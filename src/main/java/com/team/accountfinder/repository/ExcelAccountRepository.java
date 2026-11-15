package com.team.accountfinder.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.io.OutputStream;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.team.accountfinder.exception.AccountRepositoryException;
import com.team.accountfinder.model.Account;
import com.team.accountfinder.util.ExcelColumnMapper;

public class ExcelAccountRepository {
	public void updateAccount(
	        Path excelFile,
	        Account updatedAccount) {

	    validateFile(excelFile);

	    Path parentDirectory =
	            excelFile.getParent();

	    Path tempFile =
	            parentDirectory.resolve(
	                    "accounts-temp.xlsx"
	            );

	    Path backupFile =
	            parentDirectory.resolve(
	                    "accounts-backup.xlsx"
	            );

	    try (
	            InputStream inputStream =
	                    Files.newInputStream(excelFile);

	            Workbook workbook =
	                    WorkbookFactory.create(inputStream)
	    ) {

	        Sheet sheet =
	                workbook.getSheet(
	                        ACCOUNTS_SHEET
	                );

	        if (sheet == null) {

	            throw new AccountRepositoryException(
	                    "The Accounts sheet could not be found."
	            );
	        }

	        ExcelColumnMapper mapper =
	                new ExcelColumnMapper(
	                        sheet.getRow(0)
	                );

	        Row targetRow = null;

	        for (int rowIndex = 1;
	             rowIndex <= sheet.getLastRowNum();
	             rowIndex++) {

	            Row row =
	                    sheet.getRow(rowIndex);

	            if (row == null) {
	                continue;
	            }

	            String accountId =
	                    readString(
	                            row,
	                            mapper,
	                            "Account ID"
	                    );

	            if (updatedAccount
	                    .getAccountId()
	                    .equalsIgnoreCase(accountId)) {

	                targetRow = row;
	                break;
	            }
	        }

	        if (targetRow == null) {

	            throw new AccountRepositoryException(
	                    "Account not found: "
	                            + updatedAccount.getAccountId()
	            );
	        }

	        setString(
	                targetRow,
	                mapper,
	                "Availability",
	                updatedAccount.getAvailability()
	        );

	        setString(
	                targetRow,
	                mapper,
	                "Reserved By",
	                updatedAccount.getReservedBy()
	        );

	        setString(
	                targetRow,
	                mapper,
	                "Last Updated By",
	                updatedAccount.getLastUpdatedBy()
	        );


	        /*
	         * Create temporary workbook first.
	         */
	        try (OutputStream outputStream =
	                     Files.newOutputStream(
	                             tempFile
	                     )) {

	            workbook.write(
	                    outputStream
	            );
	        }


	        /*
	         * Keep backup of existing workbook.
	         */
	        Files.copy(
	                excelFile,
	                backupFile,
	                StandardCopyOption.REPLACE_EXISTING
	        );


	        /*
	         * Replace original only after temp
	         * workbook was written successfully.
	         */
	        Files.move(
	                tempFile,
	                excelFile,
	                StandardCopyOption.REPLACE_EXISTING
	        );

	        LOGGER.info(
	                "Account {} updated successfully",
	                updatedAccount.getAccountId()
	        );

	    } catch (Exception exception) {

	        LOGGER.error(
	                "Unable to update account {}",
	                updatedAccount.getAccountId(),
	                exception
	        );

	        throw new AccountRepositoryException(
	                "The account could not be updated.",
	                exception
	        );
	    }
	}
	
	private void setString(
	        Row row,
	        ExcelColumnMapper mapper,
	        String header,
	        String value) {

	    int columnIndex =
	            mapper.getColumnIndex(header);

	    Cell cell =
	            row.getCell(columnIndex);

	    if (cell == null) {
	        cell = row.createCell(columnIndex);
	    }

	    cell.setCellValue(
	            value == null
	                    ? ""
	                    : value.trim()
	    );
	}
	
	
	
	
	
	

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ExcelAccountRepository.class);

    private static final String ACCOUNTS_SHEET = "Accounts";

    private final DataFormatter formatter = new DataFormatter();

    public List<Account> loadAccounts(Path excelFile) {

        validateFile(excelFile);

        List<Account> accounts = new ArrayList<>();

        int invalidRows = 0;

        try (InputStream inputStream =
                     Files.newInputStream(excelFile);

             Workbook workbook =
                     WorkbookFactory.create(inputStream)) {

            Sheet sheet =
                    workbook.getSheet(ACCOUNTS_SHEET);

            if (sheet == null) {
                throw new AccountRepositoryException(
                        "The Excel workbook does not contain the required "
                        + "'Accounts' sheet."
                );
            }

            Row headerRow = sheet.getRow(0);

            ExcelColumnMapper mapper =
                    new ExcelColumnMapper(headerRow);

            List<String> missingHeaders =
                    mapper.getMissingRequiredHeaders();

            if (!missingHeaders.isEmpty()) {

                throw new AccountRepositoryException(
                        "Required Excel columns are missing: "
                        + String.join(", ", missingHeaders)
                );
            }

            for (int rowIndex = 1;
                 rowIndex <= sheet.getLastRowNum();
                 rowIndex++) {

                Row row = sheet.getRow(rowIndex);

                if (isEmptyRow(row)) {
                    continue;
                }

                String accountId =
                        readString(row, mapper, "Account ID");

                if (accountId.isBlank()) {

                    invalidRows++;

                    LOGGER.warn(
                            "Excel row {} skipped because Account ID is missing",
                            rowIndex + 1
                    );

                    continue;
                }

                Account account =
                        mapAccount(row, mapper);

                accounts.add(account);
            }

            LOGGER.info(
                    "Excel file loaded successfully: {} valid accounts",
                    accounts.size()
            );

            LOGGER.info(
                    "{} invalid rows found",
                    invalidRows
            );

            return accounts;

        } catch (AccountRepositoryException exception) {

            LOGGER.error(
                    "Excel validation failed: {}",
                    exception.getMessage()
            );

            throw exception;

        } catch (IOException exception) {

            LOGGER.error(
                    "Unable to read Excel file",
                    exception
            );

            throw new AccountRepositoryException(
                    "The Excel file could not be opened. "
                    + "Check that the file exists and that you have permission "
                    + "to access it.",
                    exception
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "Unexpected error while loading Excel file",
                    exception
            );

            throw new AccountRepositoryException(
                    "The account file could not be loaded. "
                    + "Please verify that it is a valid Excel .xlsx file.",
                    exception
            );
        }
    }

    private Account mapAccount(
            Row row,
            ExcelColumnMapper mapper) {

        Account account = new Account();

        account.setAccountId(
                readString(row, mapper, "Account ID")
        );

        account.setUsername(
                readString(row, mapper, "Username")
        );

        account.setPassword(
                readString(row, mapper, "Password")
        );

        account.setResidentialAccountNumber(
                readString(
                        row,
                        mapper,
                        "Residential Account Number"
                )
        );

        account.setStatus(
                readString(row, mapper, "Status")
        );

        account.setAccountCharacteristics(
                readString(
                        row,
                        mapper,
                        "Account Characteristics"
                )
        );

        account.setServices(
                readString(row, mapper, "Services")
        );
        
        account.setServiceCategory(
                readString(row,mapper,"Service Category")
        );

        account.setMobileNumber(
                readString(row, mapper, "Mobile Number")
        );

        account.setMobilityAccountNumber(
                readString(
                        row,
                        mapper,
                        "Mobility Account Number"
                )
        );

        account.setInternetB1(
                readString(row, mapper, "Internet B1")
        );

        account.setInternetPlatform(
                readString(
                        row,
                        mapper,
                        "Internet Platform"
                )
        );

        account.setModem(
                readString(row, mapper, "Modem")
        );

        account.setInternetSpeed(
                readString(
                        row,
                        mapper,
                        "Internet Speed"
                )
        );

        account.setHasPods(
                readString(row, mapper, "Has Pods")
        );

        account.setTvAccount(
                readString(row, mapper, "TV Account")
        );

        account.setTvTechnology(
                readString(
                        row,
                        mapper,
                        "TV Technology"
                )
        );

        account.setTvPlatform(
                readString(row, mapper, "TV Platform")
        );

        account.setTvEquipment(
                readString(row, mapper, "TV Equipment")
        );

        account.setPhoneNumber(
                readString(row, mapper, "Phone Number")
        );

        account.setLoopType(
                readString(row, mapper, "Loop Type")
        );

        account.setEmail(
                readString(row, mapper, "Email")
        );

        account.setProvince(
                readString(row, mapper, "Province")
        );

        account.setAddress(
                readString(row, mapper, "Address")
        );

        account.setNip(
                readString(row, mapper, "NIP")
        );

        account.setAvailability(
                readString(row, mapper, "Availability")
        );

        account.setReservedBy(
                readString(row, mapper, "Reserved By")
        );

        account.setReservedDate(
                readLocalDateTime(
                        row,
                        mapper,
                        "Reserved Date"
                )
        );

        account.setExpectedReleaseDate(
                readLocalDate(
                        row,
                        mapper,
                        "Expected Release Date"
                )
        );

        account.setLastUpdated(
                readLocalDateTime(
                        row,
                        mapper,
                        "Last Updated"
                )
        );

        account.setLastUpdatedBy(
                readString(row, mapper, "Last Updated By")
        );

        return account;
    }

    private String readString(
            Row row,
            ExcelColumnMapper mapper,
            String header) {

        int columnIndex =
                mapper.getColumnIndex(header);

        if (columnIndex < 0) {
            return "";
        }

        Cell cell = row.getCell(columnIndex);

        if (cell == null) {
            return "";
        }

        return formatter
                .formatCellValue(cell)
                .trim();
    }

    private LocalDate readLocalDate(
            Row row,
            ExcelColumnMapper mapper,
            String header) {

        int columnIndex =
                mapper.getColumnIndex(header);

        if (columnIndex < 0) {
            return null;
        }

        Cell cell = row.getCell(columnIndex);

        if (cell == null) {
            return null;
        }

        try {

            if (cell.getCellType() == CellType.NUMERIC
                    && org.apache.poi.ss.usermodel.DateUtil
                            .isCellDateFormatted(cell)) {

                return cell
                        .getLocalDateTimeCellValue()
                        .toLocalDate();
            }

        } catch (Exception exception) {

            LOGGER.warn(
                    "Invalid date value found in column '{}' at Excel row {}",
                    header,
                    row.getRowNum() + 1
            );
        }

        return null;
    }

    private LocalDateTime readLocalDateTime(
            Row row,
            ExcelColumnMapper mapper,
            String header) {

        int columnIndex =
                mapper.getColumnIndex(header);

        if (columnIndex < 0) {
            return null;
        }

        Cell cell = row.getCell(columnIndex);

        if (cell == null) {
            return null;
        }

        try {

            if (cell.getCellType() == CellType.NUMERIC
                    && org.apache.poi.ss.usermodel.DateUtil
                            .isCellDateFormatted(cell)) {

                return cell.getLocalDateTimeCellValue();
            }

        } catch (Exception exception) {

            LOGGER.warn(
                    "Invalid date/time value found in column '{}' at Excel row {}",
                    header,
                    row.getRowNum() + 1
            );
        }

        return null;
    }

    private boolean isEmptyRow(Row row) {

        if (row == null) {
            return true;
        }

        for (Cell cell : row) {

            String value =
                    formatter.formatCellValue(cell).trim();

            if (!value.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private void validateFile(Path excelFile) {

        if (excelFile == null) {
            throw new AccountRepositoryException(
                    "No Excel account file has been selected."
            );
        }

        if (!Files.exists(excelFile)) {
            throw new AccountRepositoryException(
                    "The selected Excel account file could not be found."
            );
        }

        if (!Files.isRegularFile(excelFile)) {
            throw new AccountRepositoryException(
                    "The selected account path is not a valid file."
            );
        }

        if (!Files.isReadable(excelFile)) {
            throw new AccountRepositoryException(
                    "The Excel account file cannot be read. "
                    + "Check your file permissions."
            );
        }

        String fileName =
                excelFile.getFileName()
                        .toString()
                        .toLowerCase();

        if (!fileName.endsWith(".xlsx")) {
            throw new AccountRepositoryException(
                    "Please select a valid .xlsx Excel file."
            );
        }
    }
}