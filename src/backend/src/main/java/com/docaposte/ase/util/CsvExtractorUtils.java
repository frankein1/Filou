// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Stream;

@Slf4j
@Data
@AllArgsConstructor
@Builder
public class CsvExtractorUtils {

    private static final char CSV_SEPARATOR = ';';
    private static final String CSV_HEADER = "Permission";
    private static final String CSV_VALUE_GRANT = "1";

    @Data
    public static class CsvData {
        private List<String> headers;
        private List<String> firstColumnValues;


        public CsvData(List<String> headers, List<String> firstColumnValues) {
            this.headers = headers;
            this.firstColumnValues = firstColumnValues;
        }
    }

    public static CsvData extractHeadersAndFirstColumn(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is null or empty");
        }

        List<String> headers = new ArrayList<>();
        List<String> firstColumnValues = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] line;
            boolean isFirstLine = true;

            while ((line = reader.readNext()) != null) {
                if (isFirstLine) {
                    // La première ligne contient les en-têtes
                    headers.addAll(Stream.of(line)
                            .flatMap(header -> Stream.of(header.split(String.valueOf(CSV_SEPARATOR)))) // Divise les en-têtes par ";"
                            .filter(subHeader -> !subHeader.equals(CSV_HEADER)) // Filtre les sous-en-têtes
                            .toList());
                    isFirstLine = false;
                } else {
                    // Ajouter la première colonne de chaque ligne
                    if (line.length > 0) {
                        firstColumnValues.add(line[0].split(String.valueOf(CSV_SEPARATOR))[0]);
                    }
                }
            }
        }

        return new CsvData(headers, firstColumnValues);
    }

    public static Map<String, List<String>> getAllProfilePermissions(MultipartFile file) throws IllegalArgumentException {

        Map<String, List<String>> permissionMap = new HashMap<>();

        try (CSVReader reader = new CSVReaderBuilder(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))
                .withCSVParser(new CSVParserBuilder().withSeparator(CSV_SEPARATOR).build())
                .build()) {

            List<String[]> lines = reader.readAll();

            String[] headers = lines.getFirst();

            // Initialiser les clés sauf la première (Permission)
            for (int i = 1; i < headers.length; i++) {
                permissionMap.put(headers[i].trim(), new ArrayList<>());
            }

            // Parcourir les permissions
            for (int i = 1; i < lines.size(); i++) {
                String[] row = lines.get(i);
                if (row.length != headers.length) {
                    throw new IllegalArgumentException(
                            String.format("Invalid CSV format at line %d: expected %d columns but found %d", i + 1, headers.length, row.length));
                }

                String permissionName = row[0].trim();

                for (int j = 1; j < row.length; j++) {
                    if (row[j] != null && !row[j].trim().isEmpty()) {
                        if (row[j].trim().equals(CSV_VALUE_GRANT)) {
                            permissionMap.get(headers[j].trim()).add(permissionName);
                        } else {
                            throw new IllegalArgumentException(
                                    String.format("Invalid value in CSV file. Expected '1' for granted permissions. Found %s for profile %s and permission %s",
                                            row[j], headers[j], row[0])
                            );
                        }
                    }
                }
            }

            return permissionMap;

        } catch (IOException | CsvException e) {
            throw new RuntimeException(e);
        }
    }

}
