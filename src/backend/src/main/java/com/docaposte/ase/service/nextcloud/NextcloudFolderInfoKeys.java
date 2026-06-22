// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.nextcloud;

public enum NextcloudFolderInfoKeys {
    QNAME_SIZE("size"),
    QNAME_QUOTA_AVAILABLE("quota-available-bytes");

    private final String key;

    NextcloudFolderInfoKeys(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }
}
