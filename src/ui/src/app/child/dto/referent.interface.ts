// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

interface PLacement {
    location: string;
    educatorName: string;
}

export interface Referent{
    childName:string;
    childId: number;
    parentsName:string;
    siblingsName:string;
    childPlacement: PLacement[];
    userExists: boolean;
    emailUser:string;
    age: string;
}