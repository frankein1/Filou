// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.apache.commons.lang3.StringUtils;

import lombok.experimental.UtilityClass;

@UtilityClass
public class DateUtils {

    public static ZoneId UTC_ZONE_ID = ZoneId.of("UTC");
    public static DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static LocalDate toLocalDate(Instant date) {
        return date.atZone(UTC_ZONE_ID).toLocalDate();
    }

    public static Instant truncateToYear(Instant date) {
        return  date.atZone(UTC_ZONE_ID)
                .withDayOfYear(1)
                .toLocalDate()
                .atStartOfDay(UTC_ZONE_ID)
                .toInstant();
    }

    public static Instant truncateToMonth(Instant date) {
        return  date.atZone(UTC_ZONE_ID)
                .withDayOfMonth(1)
                .toLocalDate()
                .atStartOfDay(UTC_ZONE_ID)
                .toInstant();
    }

    public static Instant stringToInstant(String value) {
        if (StringUtils.isNotBlank(value)) {
            return Instant.parse(value);
        }
        return null;
    }

    public static Instant addMonths(Instant date, Integer months) {
        return date.atZone(UTC_ZONE_ID)
                .plusMonths(months)
                .toInstant();
    }

    public static String formatAsDate(Instant instant) {
        LocalDate localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        return localDate.format(DATE_FORMATTER);
    }

}
