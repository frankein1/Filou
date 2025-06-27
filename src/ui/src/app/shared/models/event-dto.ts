// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export interface EventDto{
    name: string;
    categoryId: number;
    startDate: Date;
    endDate: Date;
    linkUrl: string;
    comment: string;
    place : string;
    mandatory? : boolean;
    type: string;
}


export interface EventRequestDto{
    childId: number;
    typeEvent: string;
    startDate: Date | null;
    endDate: Date | null;
}