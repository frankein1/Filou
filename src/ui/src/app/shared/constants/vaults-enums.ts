// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export enum EnumVaultTransferStatus {
    NOT_INITIALIZED = 'NOT_INITIALIZED',
    PENDING = 'PENDING',
    ERROR_GENERAL = 'ERROR_GENERAL',
    ERROR_QUOTA_EXCEEDED = 'ERROR_QUOTA_EXCEEDED',
    PROCESSING = 'PROCESSING',
    COMPLETED = 'COMPLETED',
}

export enum EnumVaultCreationStatus {
    VAULT_CREATED = 'VAULT_CREATED',
    VAULT_NOT_CREATED = 'VAULT_NOT_CREATED',
}