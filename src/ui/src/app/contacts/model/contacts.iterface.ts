// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {ContactTypeEnum} from "./contacts-enums";

export class NeedTypeItemDto {
    key: string;
    value: string;

    constructor(key: string, value: string) {
        this.key = key;
        this.value = value;
    }
}

export interface Contact {
    id: number;
    //type -> PERSON / ENTITY
    contactType: ContactTypeEnum;
    denomination: string;
    category: string;
    phoneNumber: string;
    isFavorite: boolean;
    url: string;
    firstName: string;
    lastName: string;
    contactName: string;
    //LINKED TO THE CATEGORY
    function: string;
    reportingStructure: string;
    mobilePhone: string;
    workPhone: string;
    email: string;
    //IN "NEED SECTION -> "other enum"
    //TODO : add enum to manage need_type
    generic: boolean
    needTypes: NeedTypeItemDto[] ;
    needTypeToShow: string;
}