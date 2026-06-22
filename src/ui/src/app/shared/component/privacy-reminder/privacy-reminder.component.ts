// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component} from "@angular/core";
import {ProfileType, User, UserProfile} from "../../models/user";
import {AuthentificationService} from "../../services/authentification.service";
import {SecurityService} from "../../../../security/service/oauth-security.service";
import {ChildService} from "../../../child/service/child.service";

@Component({
    selector: 'app-privacy-reminder',
    templateUrl: './privacy-reminder.component.html'
})
export class PrivacyReminderComponent {

    currUser: User;

    constructor(private securityService: SecurityService,
                private authentificationService: AuthentificationService,
                private childService: ChildService) {
    }

    isChildAccount() {
        return this.currUser && this.childService.isRoleChild(this.currUser);
    }

    isProfile(profileCode: string): boolean {
        if(!this.currUser) {
            this.currUser = this.securityService.getConnectedUser()
        }
        return this.authentificationService.isUserWithProfile(profileCode, this.currUser);
    }

}