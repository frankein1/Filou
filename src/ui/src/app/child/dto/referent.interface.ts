// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { F } from "@fullcalendar/core/internal-common";
import { Family } from "src/app/profile/dto/identity.interface";

interface PLacement {
    location: string;
    educatorName: string;
}

export interface ChildReferent{
    childName:string;
    firstName:string;
    lastName:string;
    childId: number;
    parentsName:string;
    parents: Family[];
    siblingsName:string;
    childPlacement: PLacement[];
    userExists: boolean;
    hasAcceptedTermsOfUse: boolean;
    emailUser:string;
    age: string;
    birthDate: string;
    vaultTransferStatus: string;
    vaultCreationStatus: string;
}