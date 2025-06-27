// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.mail;

import lombok.Getter;

@Getter
public class ResourceContent {

    private String content;

    public ResourceContent(String content) {
        this.content = content;
    }

    public ResourceContent set(String key, String value) {
        String keyPattern = "%" + key + "%";
        content = content.replace(keyPattern, value);
        return this;
    }

}
