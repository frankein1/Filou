// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.mail;

import org.passay.*;

import java.util.Arrays;
import java.util.List;

public class PasswordGen {

    private PasswordGen(){
        // Private constructor to prevent instantiation
    }

    public static String generatePassword() {
        PasswordGenerator gen = new PasswordGenerator();

        List<CharacterRule> rules = Arrays.asList(
                new CharacterRule(EnglishCharacterData.LowerCase, 1),
                new CharacterRule(EnglishCharacterData.UpperCase, 1),
                new CharacterRule(EnglishCharacterData.Digit, 1),
                new CharacterRule(new CharacterData() {
                    public String getErrorCode() {
                        return IllegalCharacterRule.ERROR_CODE;
                    }

                    public String getCharacters() {
                        return "!@#$%^&*()_+";
                    }
                }, 1)
        );

        return gen.generatePassword(12, rules);
    }
}