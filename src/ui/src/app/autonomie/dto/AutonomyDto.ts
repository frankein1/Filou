// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export interface Child {

    childId: number;
    childName: string;
}

export interface thematicList {
    checked: boolean;

    thematic: string;
    thematicId: number;
}


export interface AutonomyDto {

    children: Child[];
    thematicList: thematicList[];
}