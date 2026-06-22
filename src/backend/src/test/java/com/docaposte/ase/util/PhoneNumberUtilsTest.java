// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PhoneNumberUtilsTest {

    @Test
    public void numberKO() {
        assertNull(PhoneNumberUtils.getValidMobileNumber("0102030405"));
        assertNull(PhoneNumberUtils.getValidMobileNumber("062030405"));
        assertNull(PhoneNumberUtils.getValidMobileNumber("0820304055"));
        assertNull(PhoneNumberUtils.getValidMobileNumber("072304055"));
        assertNull(PhoneNumberUtils.getValidMobileNumber("3360304055"));
        assertNull(PhoneNumberUtils.getValidMobileNumber("003360304055"));
    }

    @Test
    public void validAddDialingCode() {
        assertEquals("33702030104", PhoneNumberUtils.getValidMobileNumber("0702030104"));
        assertEquals("33602030104", PhoneNumberUtils.getValidMobileNumber("0602030104"));
    }

    @Test
    public void alreadyValid() {
        assertEquals("33702030104", PhoneNumberUtils.getValidMobileNumber("33702030104"));
        assertEquals("33602030104", PhoneNumberUtils.getValidMobileNumber("33602030104"));

        assertEquals("+33702030104", PhoneNumberUtils.getValidMobileNumber("+33702030104"));
        assertEquals("+33602030104", PhoneNumberUtils.getValidMobileNumber("+33602030104"));

        assertEquals("0033702030104", PhoneNumberUtils.getValidMobileNumber("0033702030104"));
        assertEquals("0033602030104", PhoneNumberUtils.getValidMobileNumber("0033602030104"));
    }

    @Test
    public void buildListPhoneValid() {
        assertEquals("0102030405 / 0102030405 / 0102030405", PhoneNumberUtils.buildListPhone("0102030405", "0102030405", "0102030405"));
        assertEquals("0102030405 / 0102030405", PhoneNumberUtils.buildListPhone(null, "0102030405", "0102030405"));
        assertEquals("0102030405 / 0102030405", PhoneNumberUtils.buildListPhone("0102030405", null, "0102030405"));
        assertEquals("0102030405 / 0102030405", PhoneNumberUtils.buildListPhone("0102030405", "0102030405",null));
        assertEquals("0102030405", PhoneNumberUtils.buildListPhone(null, null, "0102030405"));
        assertEquals("0102030405", PhoneNumberUtils.buildListPhone(null, "0102030405", null));
        assertEquals("0102030405", PhoneNumberUtils.buildListPhone("0102030405", null, null));
        assertEquals("", PhoneNumberUtils.buildListPhone(null, null, null));
    }

}
