// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export enum LinkVariant {
    PRIMARY = 'PRIMARY',
    SECONDARY = 'SECONDARY',
}

export enum LinkSize {
    SMALL = 'SMALL',
    MEDIUM = 'MEDIUM',
    LARGE = 'LARGE',
}

export enum LinkState {
    DEFAULT = 'DEFAULT',
    HOVER = 'HOVER',
    FOCUS = 'FOCUS',
    DISABLED = 'DISABLED',
}

export enum LinkLogo {
    NONE = 'none',
    CERTIFICATE = 'certificate',
    X = 'x',
    RIGHT_ARROW = 'link-arrow-right',
    LINK = 'link/blue-link',
    EXTERNAL_LINK = ''
}

export enum LinkType {
    LINK = 'LINK',
    ACCESS_LINK = 'ACCESS_LINK',
}