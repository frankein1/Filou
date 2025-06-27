// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit} from '@angular/core';
import { AuthentificationService } from 'src/app/shared';
import {OrganisationService} from "../../service/organisation.service";
import {User} from "../../../shared/models/user";
import {NavigationEnum} from "../../../shared/constants/navigation.enum";

@Component({
  selector: 'app-organisation-header',
  templateUrl: './organisation-header.component.html',
  styleUrl: './organisation-header.component.scss'
})
export class OrganisationHeaderComponent implements OnInit{
  data ;
  user: User;

  constructor(private authentificationService: AuthentificationService, private organisationService: OrganisationService) {
    this.initInfosUser();
  }

  initInfosUser() {
    const userJson = localStorage.getItem('securityUser');
    if (!userJson) {
      return false;
    }
    this.user = JSON.parse(userJson) as User;
  }

  isRoleManagerAndTypeStructure(type:string) : boolean{
    return this.authentificationService.isRoleManagerAndTypeStructure(type);
  }

  isTypeStructure(type:string) : boolean{
    return this.authentificationService.isTypeStructure(type);
  }

  ngOnInit(): void {
    this.authentificationService.getCurrentUser().subscribe(value => {
      this.data = value.structureName
    })
  }

    protected readonly NavigationEnum = NavigationEnum;
}
