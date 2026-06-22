// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export interface VerticalTabElement {
    label: string,
    value: string,
    disabled?: boolean,
}

//Interface for the vertical tab component
export interface VerticalTab {
    tabs: VerticalTabElement[],
    activeTab: VerticalTabElement,
    genTabsVerticalTabs: VerticalTabElement[]
}