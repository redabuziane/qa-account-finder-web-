package com.team.accountfinder.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;

public class ExcelColumnMapper {

    public static final List<String> REQUIRED_HEADERS = List.of(
            "Account ID",
            "Username",
            "Password",
            "Residential Account Number",
            "Status",
            "Account Details",
            "Services",
            "Service Category",
            "Mobile Number",
            "Mobility Account Number",
            "Internet B1",
            "Internet Platform",
            "Modem",
            "Internet Speed",
            "Has Pods",
            "TV Account",
            "TV Technology",
            "Customer Type",
            "TV Equipment",
            "Phone Number",
            "Loop Type",
            "Email",
            "Province",
            "Address",
            "Availability",
            "Reserved By",
            "Reserved Date",
            "Expected Release Date",
            "Brand",
            "NIP"
    );

    private final Map<String, Integer> columnIndexes = new HashMap<>();

    public ExcelColumnMapper(Row headerRow) {

        if (headerRow == null) {
            throw new IllegalArgumentException(
                    "The Accounts sheet does not contain a header row."
            );
        }

        DataFormatter formatter = new DataFormatter();

        for (int columnIndex = 0;
             columnIndex < headerRow.getLastCellNum();
             columnIndex++) {

            String header = formatter
                    .formatCellValue(headerRow.getCell(columnIndex))
                    .trim();

            if (!header.isEmpty()) {
                columnIndexes.put(
                        header.toLowerCase(),
                        columnIndex
                );
            }
        }
    }

    public int getColumnIndex(String headerName) {

        Integer columnIndex =
                columnIndexes.get(headerName.toLowerCase());

        if (columnIndex == null) {
            return -1;
        }

        return columnIndex;
    }

    public boolean hasColumn(String headerName) {

        return columnIndexes.containsKey(
                headerName.toLowerCase()
        );
    }

    public List<String> getMissingRequiredHeaders() {

        List<String> missingHeaders = new ArrayList<>();

        for (String requiredHeader : REQUIRED_HEADERS) {

            if (!hasColumn(requiredHeader)) {
                missingHeaders.add(requiredHeader);
            }
        }

        return missingHeaders;
    }
}