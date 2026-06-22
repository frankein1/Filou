// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export class VaultClientDto{
    phoneNumber: string;
    childId: number;

    constructor(phoneNumber: string, childId: number) {
        this.phoneNumber = phoneNumber;
        this.childId = childId;
    }
}