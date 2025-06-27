// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export class SimpleNextcloudAttendeeDTO{
    email: string;
    value: string;
    constructor(email: string, value: string){
        this.email = email;
        this.value = value;
    }
}