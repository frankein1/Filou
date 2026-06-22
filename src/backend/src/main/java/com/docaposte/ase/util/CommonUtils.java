// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.stream.Collectors;

import com.docaposte.ase.dto.ChildDto;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.UrlValidator;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.docaposte.ase.dto.DepartmentDto;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
public class CommonUtils {

    private static final int READ_TIMEOUT = 10 * 60 * 1000;
    private static final int CONNECT_TIMEOUT = 10 * 1000;

    public String calculateAge(LocalDate date) {

        // Get the current date
        LocalDate today = LocalDate.now();

        // Calculate the age in years
        long ageInYears = ChronoUnit.YEARS.between(date, today);

        // If the age is >= 2, return the age in years
        if (ageInYears >= 2) {
            return ageInYears + " ans";
        } else {
            // If age is less than 2, calculate age in months
            long ageInMonths = ChronoUnit.MONTHS.between(date, today);
            return ageInMonths + " mois";
        }

    }

    public boolean isValidURL(String url) {
        try {
            UrlValidator validator = new UrlValidator(new String[]{"http", "https"});
            return validator.isValid(url);
        } catch (Exception e) {
            return false;
        }
    }

    public static void checkEmailAllowList(String email, DepartmentDto department) {
        if (StringUtils.isNotEmpty(email) &&
                department.getEmailAllowList() != null && !department.getEmailAllowList().isEmpty()) {
            boolean emailAllowed = department.getEmailAllowList()
                    .stream()
                    .anyMatch(p -> StringUtils.isNotEmpty(p) && email.toLowerCase().contains(p.toLowerCase()));
            if (!emailAllowed) {
                throw new BadRequestArgumentsException("An email address is not in allow list");
            }
        }
    }

    public String ageWithDate(LocalDate date, String birthDay) {

        // Get the current date
        LocalDate today = LocalDate.now();

        // Calculate the age in years
        long ageInYears = ChronoUnit.YEARS.between(date, today);

        // If the age is >= 2, return the age in years
        if (ageInYears >= 2) {
            return birthDay + " (" + ageInYears + " ans)";
        } else {
            // If age is less than 2, calculate age in months
            long ageInMonths = ChronoUnit.MONTHS.between(date, today);
            return birthDay + " (" + ageInMonths + " mois)";
        }

    }

    public String calculateAgeChild(LocalDate date) {
        long ageInYears = ChronoUnit.YEARS.between(date, LocalDate.now());
        return ageInYears + " ans";
    }

    public int getAgeInt(LocalDate birthDate) {
        return Math.toIntExact(ChronoUnit.YEARS.between(birthDate, LocalDate.now()));
    }

    public boolean isAdult(LocalDate birthDate) {
        return getAgeInt(birthDate) >= 18;
    }

    public boolean isTeenager(LocalDate birthDate) {
        return getAgeInt(birthDate) >= 15 && getAgeInt(birthDate) < 18;
    }

    public boolean hasAge(LocalDate birthDate, int age) {
        return getAgeInt(birthDate) >= age;
    }

    public String convertAgeInString(int year) {

        if (year <= 0) {
            return "ma naissance";
        } else if (year == 1) {
            return "mes " + year + " an";
        } else {
            return "mes " + year + " ans";
        }
    }

    public int calculateAge(int birthYear, int year) {
        return year - birthYear;
    }

    public String formatNumber(String phone) {

        if (phone != null && !phone.isEmpty()) {
            // Use regex to format the phone number with spaces every 2 digits
            String formattedPhoneNumber = phone.replaceAll("(\\d{2})(?=\\d)", "$1 ");

            // Trim the trailing space if necessary
            formattedPhoneNumber = formattedPhoneNumber.trim();

            return formattedPhoneNumber;
        } else {
            return "";
        }
    }

    public static StreamingResponseBody createZipFile(Map<String, InputStream> mapFileNameContent) {
        return outputStream -> {
            try (ZipArchiveOutputStream zipOut = new ZipArchiveOutputStream(outputStream)) {
                for (Map.Entry<String, InputStream> fileEntry : mapFileNameContent.entrySet()) {
                    String fileName = fileEntry.getKey();
                    InputStream fileContentStream = fileEntry.getValue();

                    ZipArchiveEntry zipEntry = new ZipArchiveEntry(fileName);
                    zipOut.putArchiveEntry(zipEntry);

                    IOUtils.copy(fileContentStream, zipOut);

                    // Fermer l'entrée dans le ZIP
                    zipOut.closeArchiveEntry();
                    fileContentStream.close();
                }
            }
        };
    }

    public static MediaType getMediaType(String contentType) {
        try {
            return MediaType.valueOf(contentType);
        } catch (Exception e) {
            log.warn("Can not get media type for content-type {}", contentType, e);
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    public static void streamContentFromUrl(String uriFile, OutputStream outputStream, boolean proxyEnabled, String proxyHost, int proxyPort, String token)
            throws IOException, URISyntaxException {
        URL url = new URI(uriFile).toURL();
        HttpURLConnection connection = null;
        try {
            if (proxyEnabled) {
                Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(proxyHost, proxyPort));
                connection = (HttpURLConnection) url.openConnection(proxy);
            } else {
                connection = (HttpURLConnection) url.openConnection();
            }

            connection.setRequestProperty("Authorization", "Bearer " + token);
            connection.setRequestProperty("OCS-APIRequest", "true");
            connection.setRequestMethod("GET");

            connection.setConnectTimeout(CONNECT_TIMEOUT); // timeout to connect
            connection.setReadTimeout(READ_TIMEOUT);   // timeout to read data

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                String errorMessage = "";
                try (InputStream errorStream = connection.getErrorStream()) {
                    if (errorStream != null) {
                        errorMessage = IOUtils.toString(errorStream, StandardCharsets.UTF_8);
                    }
                }
                throw new IOException("Error during download,  HTTP code : "
                        + responseCode + ". Error : " + errorMessage);
            }

            try (InputStream inputStream = connection.getInputStream()) {
                IOUtils.copy(inputStream, outputStream);
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public static String extractParameterFromRequest(HttpServletRequest request, String paramName) {
        Map<String, String> mapParameters = request.getParameterMap().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> String.join(",", e.getValue())));
        if (mapParameters.containsKey(paramName)) {
            return mapParameters.get(paramName);
        }
        return null;
    }

    public static boolean hasAgeForAutonomy(ChildDto child) {
        Integer minimumAge = child.getDepartment().getAutonomyMinimumAge();
        return getAgeInt(child.getPerson().getDateOfBirth()) >= minimumAge;
    }
}