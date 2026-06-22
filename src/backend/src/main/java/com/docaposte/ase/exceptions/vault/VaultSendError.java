// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.exceptions.vault;

public class VaultSendError extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public VaultSendError(String message) {
        super(message);
    }
}
