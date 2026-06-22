// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.enums;

public enum EnumSizeUnits {
    BYTES, KB, MB, GB;

    public double convertFromBytes(double bytes) {
        switch (this) {
            case KB: return bytes / 1024.0;
            case MB: return bytes / (1024.0 * 1024);
            case GB: return bytes / (1024.0 * 1024 * 1024);
            default: return bytes;
        }
    }
}
