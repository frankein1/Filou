// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Family } from "src/app/profile/dto/identity.interface";

interface Event {
    location: string;
    educatorName: string;
    typeOfCare: string;
}

export class OfficerDirectionDept {
    childName: string;
    firstName:string;
    lastName:string;
    childId:number;
    parents: Family[];
    referentsName: string;
    siblingsNumber: string;
    city: string;
    userExists: boolean;
    hasAcceptedTermsOfUse: boolean;
    childPlacement: Event[];
    actorType: string;
}