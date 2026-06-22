// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import java.time.LocalDateTime;

public class DataProcessingLocker {

    private static final long MAX_LOCK_TIME_MINUTES = 5;
    LocalDateTime lockDate;

    public void lock() {
        lockDate = LocalDateTime.now();
    }

    public void release() {
        lockDate = null;
    }

    public boolean isLocked() {
        return lockDate != null && LocalDateTime.now().isBefore(lockDate.plusMinutes(MAX_LOCK_TIME_MINUTES));
    }

}
