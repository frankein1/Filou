// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {SecurityService} from "../../../security/service/oauth-security.service";

@Injectable({
    providedIn: 'root'
})
export class FrontControlService {
    private userCode: string;

    constructor(
        private authentificationService: SecurityService
    ) {
        this.userCode = authentificationService.getConnectedUser().profile.code;
    }

    get UserCode(): string {
        return this.userCode;
    }

    generateMessage(messageType: string){
        const userType = this.UserCode === 'YOUNG' ? 'young_labels' : 'other_labels';
        return `menuProfilEnfant.menu4.${userType}.${messageType}`;
    }
}