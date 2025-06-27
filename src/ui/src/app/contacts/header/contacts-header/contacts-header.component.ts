// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component} from '@angular/core';
import {FrontControlService} from 'src/app/profile/service/front_control.service';
import {AuthentificationService} from 'src/app/shared';
import {DropdownEntryDto} from 'src/app/shared/models/menu-dto';
import {User} from 'src/app/shared/models/user';
import {SecurityService} from 'src/security/service/oauth-security.service';
import {FilterEnum} from "../../model/contacts-enums";
import {TranslateService} from "@ngx-translate/core";
import {NavigationService} from "../../../shared/services/navigation.service";
import {NavigationEnum} from "../../../shared/constants/navigation.enum";

@Component({
  selector: 'app-contacts-header',
  templateUrl: './contacts-header.component.html',
  styleUrl: './contacts-header.component.scss'
})
export class ContactsHeaderComponent {

  user: User;

  dropdownTitle: string;

  dropdownList: DropdownEntryDto[] = [
    { id: 'allContactsNavItem', route: NavigationEnum.CONTACTS_ALL, label: "contact.header.filter.ALL", permissions: ["CONTACTS_VIEW"], category: FilterEnum.ALL },
    { id: 'needNavItem', route: NavigationEnum.CONTACTS_NEED, label: "contact.header.filter.NEED", permissions: ["CONTACTS_VIEW"], category: FilterEnum.NEED },
    { id: 'aseNavItem', route: NavigationEnum.CONTACTS_ASE, label: "contact.header.filter.ASE", permissions: ["CONTACTS_VIEW"], category: FilterEnum.ASE },
    { id: 'adminNavItem', route: NavigationEnum.CONTACTS_ADMIN, label: "contact.header.filter.ADMINISTRATIVE", permissions: ["CONTACTS_VIEW"], category: FilterEnum.ADMINISTRATIVE },
    { id: 'healthNavItem', route: NavigationEnum.CONTACTS_HEALTH, label: "contact.header.filter.HEALTH", permissions: ["CONTACTS_VIEW"], category: FilterEnum.HEALTH },
    { id: 'schoolNavItem', route: NavigationEnum.CONTACTS_SCHOOL, label: "contact.header.filter.SCHOOLING", permissions: ["CONTACTS_VIEW"], category: FilterEnum.SCHOOLING },
    { id: 'utilsNavItem', route: NavigationEnum.CONTACTS_USEFULL, label: "contact.header.filter.UTILS", permissions: ["CONTACTS_VIEW"], category: FilterEnum.UTILS },
    { id: 'otherNavItem', route: NavigationEnum.CONTACTS_OTHER, label: "contact.header.filter.OTHER", permissions: ["CONTACTS_VIEW"], category: FilterEnum.OTHER },
  ];

  constructor(private authentificationService: AuthentificationService,
    private securityService: SecurityService,
    private frontControlService: FrontControlService,
    private translateService: TranslateService,
    private navigationService: NavigationService
              ) {
  }

  ngOnInit() {
    this.initInfosUser();
    this.initDropdownList();
  }

  initDropdownList() {
    this.dropdownList = this.dropdownList.filter(entry => this.hasAnyPermission(entry.permissions));
    const routePath = this.navigationService.getCurrentUrl();
    this.dropdownList.forEach(entry => {
      if (routePath.includes(entry.route)) {
        this.translateService.get(entry.label).subscribe((translation: string) => {
          this.dropdownTitle = translation;
        });
      }
    });
  }

  initInfosUser() {
    this.user = this.securityService.getConnectedUser();
  }

  hasAnyPermission(permissions: string[]): boolean {
    return this.authentificationService.userHasAnyPermission(permissions);
  }

  navigateTo(route: NavigationEnum, type: string) {
    this.navigationService.relativeNavigateTo(route, {type: type});
  }

}
