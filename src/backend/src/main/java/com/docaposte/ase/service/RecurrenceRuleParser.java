// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.HashMap;
import java.util.Map;

public class RecurrenceRuleParser {

    private RecurrenceRuleParser() {
    }

    public static String parseRRule(String rrule) {
        Map<String, String> ruleMap = new HashMap<>();

        // Décomposer la règle RRule en composants
        for (String part : rrule.split(";")) {
            String[] keyValue = part.split("=");
            if (keyValue.length == 2) {
                ruleMap.put(keyValue[0], keyValue[1]);
            }
        }

        StringBuilder result = new StringBuilder();

        // Gérer la fréquence (FREQ)
        String freq = ruleMap.get("FREQ");
        if (freq != null) {
            switch (freq) {
                case "DAILY":
                    result.append("Tous les jours");
                    break;
                case "WEEKLY":
                    result.append("Toutes les semaines");
                    break;
                case "MONTHLY":
                    result.append("Tous les mois");
                    break;
                case "YEARLY":
                    result.append("Tous les ans");
                    break;
                default:
                    result.append("Tous les jours");

            }
        }

        // Gérer l'intervalle (INTERVAL)
        String interval = ruleMap.get("INTERVAL");
        if (interval != null && !interval.equals("1")) {
            int intervalValue = Integer.parseInt(interval);
            switch (freq) {
                case "DAILY":
                    result.append(", tous les ").append(intervalValue).append(" jours");
                    break;
                case "WEEKLY":
                    result.append(", toutes les ").append(intervalValue).append(" semaines");
                    break;
                case "MONTHLY":
                    result.append(", tous les ").append(intervalValue).append(" mois");
                    break;
                case "YEARLY":
                    result.append(", tous les ").append(intervalValue).append(" ans");
                    break;
                case null:
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + freq);
            }
        }

        // Gérer les jours du mois (BYMONTHDAY)
        String byMonthDay = ruleMap.get("BYMONTHDAY");
        if (byMonthDay != null) {
            result.append(", les ").append(formatList(byMonthDay)).append(" du mois");
        }

        // Gérer les jours de la semaine (BYDAY)
        String byDay = ruleMap.get("BYDAY");
        if (byDay != null) {
            result.append(", chaque ").append(formatDaysOfWeek(byDay));
        }

        // Gérer les mois spécifiques (BYMONTH)
        String byMonth = ruleMap.get("BYMONTH");
        if (byMonth != null) {
            result.append(", en ").append(formatMonths(byMonth));
        }

        // Gérer la date de fin (UNTIL)
        String until = ruleMap.get("UNTIL");
        if (until != null) {
            result.append(", jusqu'au ").append(formatDate(until));
        }

        return result.toString();
    }

    // Formate une liste de jours ou de mois en ajoutant des virgules
    private static String formatList(String list) {
        String[] items = list.split(",");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < items.length; i++) {
            result.append(items[i]);
            if (i < items.length - 2) {
                result.append(", ");
            } else if (i == items.length - 2) {
                result.append(" et ");
            }
        }
        return result.toString();
    }

    // Formate les jours de la semaine
    private static String formatDaysOfWeek(String byDay) {
        Map<String, String> daysOfWeek = Map.of(
                "MO", "lundi",
                "TU", "mardi",
                "WE", "mercredi",
                "TH", "jeudi",
                "FR", "vendredi",
                "SA", "samedi",
                "SU", "dimanche"
        );

        String[] days = byDay.split(",");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < days.length; i++) {
            result.append(daysOfWeek.getOrDefault(days[i], days[i]));
            if (i < days.length - 2) {
                result.append(", ");
            } else if (i == days.length - 2) {
                result.append(" et ");
            }
        }
        return result.toString();
    }

    // Formate les mois
    private static String formatMonths(String byMonth) {
        Map<String, String> monthsOfYear = Map.ofEntries(
                Map.entry("1", "janvier"),
                Map.entry("2", "février"),
                Map.entry("3", "mars"),
                Map.entry("4", "avril"),
                Map.entry("5", "mai"),
                Map.entry("6", "juin"),
                Map.entry("7", "juillet"),
                Map.entry("8", "août"),
                Map.entry("9", "septembre"),
                Map.entry("10", "octobre"),
                Map.entry("11", "novembre"),
                Map.entry("12", "décembre")
        );

        String[] months = byMonth.split(",");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < months.length; i++) {
            result.append(monthsOfYear.getOrDefault(months[i], months[i]));
            if (i < months.length - 2) {
                result.append(", ");
            } else if (i == months.length - 2) {
                result.append(" et ");
            }
        }
        return result.toString();
    }

    // Formate la date (ex: UNTIL=20251106 -> "6 novembre 2025")
    private static String formatDate(String until) {
        String year = until.substring(0, 4);
        String month = until.substring(4, 6);
        String day = until.substring(6, 8);

        return day + " " + formatMonths(month) + " " + year;
    }
}
