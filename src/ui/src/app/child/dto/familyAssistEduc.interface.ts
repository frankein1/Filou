// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Family } from "src/app/profile/dto/identity.interface";

export interface FamilyAssistEduc{
    childId: number;
    firstName:string;
    lastName:string;
    parents: Family[];
    childName:string;
    parentsName:string;
    referentsName: string;
    siblingsNames:string;
    emailUser:string;
    userExists: string;
    hasAcceptedTermsOfUse: boolean;
    age: string;
}