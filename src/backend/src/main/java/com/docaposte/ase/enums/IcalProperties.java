// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

public enum IcalProperties {
    SUMMARY("SUMMARY"),
    DESCRIPTION("DESCRIPTION"),
    DTSTART("DTSTART"),
    DTEND("DTEND"),
    UID("UID"),
    LOCATION("LOCATION"),
    ATTENDEE("ATTENDEE"),
    CATEGORIES("CATEGORIES"),
    ORGANIZER("ORGANIZER"),
    REPEATRULE("RRULE"),
    STATUS("STATUS");

    private final String value;

    IcalProperties(String summary) {
        this.value = summary;
    }

    public String getValue() {
        return value;
    }

    public static IcalProperties fromString(String text) {
        for (IcalProperties b : IcalProperties.values()) {
            if (b.value.equalsIgnoreCase(text)) {
                return b;
            }
        }
        return null;
    }
}
