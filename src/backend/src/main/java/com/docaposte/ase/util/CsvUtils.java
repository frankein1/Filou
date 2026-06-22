// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.compress.archivers.zip.ZipFile.Builder;

import com.opencsv.bean.CsvBindByName;

import jakarta.validation.ConstraintViolation;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
public class CsvUtils {

    public static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,30}$";
    public static final String EMAIL_REGEX_NULLABLE = "^$|^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,30}$";
    public static final String EMAIL_ERROR_MESSAGE = "must match email format";
    public static final String PHONE_REGEX = "^$|^(\\d{2}[ .-]?){4}\\d{2}$";
    public static final String PHONE_ERROR_MESSAGE = "it must be empty or written as pairs of digits, optionally separated by spaces, dots, or hyphens";
    public static final String SOCIAL_SECURITY_NUMBER_REGEX = "^$|^\\d{15}$";
    public static final String SOCIAL_SECURITY_NUMBER_ERROR_MESSAGE = "must be exactly 15 characters";
    public static final String NAME_REGEX = "^[\\p{L}][\\p{L} \\-']*$";
    public static final String NAME_ERROR_MESSAGE = "must start with a letter and contain only letters, spaces, hyphens or apostrophes";

    public Map<String, byte[]> extractZipFile(byte[] zipFile) throws IOException {

        Map<String, byte[]> filesList = new HashMap<>();

        Builder zipFileBuilder = new ZipFile.Builder().setByteArray(zipFile);
        try (ZipFile zipFileTemp = zipFileBuilder.get()) {
            Enumeration<ZipArchiveEntry> it = zipFileTemp.getEntries();

            while (it.hasMoreElements()) {

                ZipArchiveEntry entry = it.nextElement();
                if (entry.isDirectory()) {
                    log.warn("Zip entry file is skipped because directory : {}", entry.getName());
                    continue;
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();

                zipFileTemp.getInputStream(entry).transferTo(baos);
                filesList.put(getFileName(entry.getName()), baos.toByteArray());
            }

        } catch (IOException e) {
            log.error("Error while reading zip file");
        }
        return filesList;
    }

    private String getFileName(String pathString) {
        Path path = Paths.get(pathString);
        return path.getFileName().toString();
    }

    public static <T> String getBindingName(ConstraintViolation<T> violation) {
        T invalidObject = violation.getRootBean();
        // Récupérer le chemin du champ (propriété)
        String fieldName = violation.getPropertyPath().toString();
        try {
            // Utiliser la réflexion pour obtenir le champ correspondant
            Field field = invalidObject.getClass().getDeclaredField(fieldName);
            // Récupérer les annotations sur ce champ
            CsvBindByName csvBindByName = field.getAnnotation(CsvBindByName.class);
            return csvBindByName.column();
        } catch (NoSuchFieldException e) {
            log.error("Error getting binding name", e);
        }
        return null;
    }
}