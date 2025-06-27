// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

interface Event {
    location: string;
    educatorName: string;
    typeOfCare: String;
}

export interface OfficerDirectionDept {
    childName: string;
    childId:Number;
    referentsName: string;
    siblingsNumber: string;
    city: string;
    userExists: boolean;
    childPlacement: Event[];
    actorType: string;
}