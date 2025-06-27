// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import com.docaposte.ase.entity.Person;
import com.sun.xml.xsom.impl.scd.Iterators;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;


public class PhoneNumberUtils {
    private static final String FRENCH_DIALING_CODE = "33";
    private static final Pattern MOBILE_PATTERN_WITH_DIALING_CODE = Pattern.compile(
            "^(\\+33|0033|33)[67]\\d{8}$"
            );
    private static final Pattern MOBILE_PATTERN = Pattern.compile(
            "^0[67]\\d{8}$"
            );

    public static String getValidMobileNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return null;
        }
        String normalizedNumber = phoneNumber.replaceAll("[\\s\\-.]", "");
        if(MOBILE_PATTERN_WITH_DIALING_CODE.matcher(normalizedNumber).matches()) {
            //NUmber is already with right format
            return normalizedNumber;
        }
        if(MOBILE_PATTERN.matcher(normalizedNumber).matches()) {
            //Add french dialing code
            return FRENCH_DIALING_CODE + normalizedNumber.substring(1);
        }
        return null;
    }

    public static String formatForTel(String phoneNumber){
        if(phoneNumber == null){
            return null;
        }
        return phoneNumber.replaceAll("[\\s\\-.]", "");
    }

    /**
     * Get the phone numbers of a person
     * @param person is the person to get the phone numbers from
     * @return a map of phone numbers (KEYS : PHONE, MOBILE, WORK) [if exists]
     */
    public static Map<String, String> getPhonesNumbers(Person person) {
        Map<String, String> phoneMap = new HashMap<>();
        if(person.getWorkPhone() != null && !person.getWorkPhone().isEmpty()) {
            phoneMap.put("WORK", PhoneNumberUtils.formatForTel(person.getWorkPhone()));
        }
        if(person.getMobilePhone() != null && !person.getMobilePhone().isEmpty()) {
            phoneMap.put("MOBILE", PhoneNumberUtils.formatForTel(person.getMobilePhone()));
        }
        if(person.getPhone() != null && !person.getPhone().isEmpty()) {
            phoneMap.put("PHONE", PhoneNumberUtils.formatForTel(person.getPhone()));
        }
        return phoneMap;
    }

}
