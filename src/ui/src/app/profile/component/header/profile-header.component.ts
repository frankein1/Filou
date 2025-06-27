// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit} from '@angular/core';
import {AuthentificationService} from 'src/app/shared';
import {User} from "../../../shared/models/user";
import {SecurityService} from 'src/security/service/oauth-security.service';
import {Router} from '@angular/router';
import {DropdownEntryDto} from 'src/app/shared/models/menu-dto';
import {ChildService} from "../../../child/service/child.service";
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
  selector: 'app-profile-header',
  templateUrl: './profile-header.component.html',
  styleUrl: './profile-header.component.scss'
})
export class ProfileHeaderComponent implements OnInit{
  data ;
  user: User;

  dropdownTitle : string;

  dropdownList: DropdownEntryDto[] = [
      { id:'ficheIdentiteNavItem', route: NavigationEnum.PROFILE_ID, label: "Fiche d'identité",
        permissions: ["IDENTITY_VIEW","HEALTH_VIEW","EDUCATION_VIEW","HOBBIES_VIEW"]},
      {  id:'familleNavItem', route: NavigationEnum.PROFIL_FAMILY, label: "Famille", permissions: ["FAMILY_PARENT_VIEW","FAMILY_SIBLING_VIEW","FAMILY_OTHER_VIEW"]},
      {  id:'personnaliteNavItem', route: NavigationEnum.PROFIL_PERSONNALITY, label: "Portrait", permissions: ["CHARACTER_VIEW","ADULT_CHARACTER_VIEW","INTEREST_VIEW"]},
      {  id:'habitudesNavItem', route: NavigationEnum.PROIFLE_HABIT, label: "Habitudes de vie", permissions: ["SLEEP_VIEW","HYGIENE_VIEW","MEAL_VIEW"]},
      {  id:'parcoursNavItem', route: NavigationEnum.PROFILE_PARCOURS, label: "Parcours de vie", permissions: ["TIMELINE_VIEW"]},
    ];

  constructor(private authentificationService: AuthentificationService, 
    private securityService: SecurityService,
    private childService: ChildService,
    private navigationService: NavigationService) {
  }

  ngOnInit() {
    this.initInfosUser();
    this.initDropdownList();
    this.data = this.user.structureName;
  }

  initDropdownList() {
    this.dropdownList = this.dropdownList.filter(entry => this.hasAnyPermission(entry.permissions));
    const routePath = this.navigationService.getCurrentUrl();
    this.dropdownList.forEach(entry => {
      if (routePath.includes(entry.route)) {
        this.dropdownTitle = entry.label;
      }
    });
  }

  initInfosUser() {
    this.user = this.securityService.getConnectedUser();
  }

  hasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  hasAnyPermission(permissions: string[]): boolean {
    return this.authentificationService.userHasAnyPermission(permissions);
  }

  getHeaderTitle() {
    const currUser = this.securityService.getConnectedUser();
    if (this.childService.isRoleChild(currUser)) {
      return "Mon profil";
    } else {
      return "Profil";
    }
  }

  navigateTo(route: NavigationEnum, type: string) {
    this.navigationService.relativeNavigateTo(route, {type: type});
  }
}
