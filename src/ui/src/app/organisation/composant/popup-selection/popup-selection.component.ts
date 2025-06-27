// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit} from '@angular/core';
import {Router} from "@angular/router";
import {SecurityService} from "../../../../security/service/oauth-security.service";
import {FormBuilder, FormGroup} from "@angular/forms";
import {OrganisationService} from "../../service/organisation.service";
import {User} from "../../../shared/models/user";
import {AuthentificationService, UtilsService} from "../../../shared";
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
  selector: 'app-popup-selection',
  templateUrl: './popup-selection.component.html',
  styleUrl: './popup-selection.component.scss'
})
export class PopupSelectionComponent implements OnInit {
  organisationForm: FormGroup;
  selectedType ;
  utilisateur: User;
  constructor(private router: Router,
     private securityService: SecurityService,
     private fb: FormBuilder, private utilsService: UtilsService,
     private organisationService : OrganisationService,
     private navigationService : NavigationService
  ) {
  }
  ngOnInit(): void {
    this.organisationForm = this.fb.group({
      organisationType: ['']
    });
    this.initInfosUser();
  }
  logout() {
    return this.securityService.logout();
  }
  initInfosUser() {
    const utilisateurJson = localStorage.getItem('securityUser');
    if (!utilisateurJson) {
      return false;
    }
    this.utilisateur = JSON.parse(utilisateurJson) as User;
  }
  save(){
    this.utilsService.showSpinner();
    this.selectedType = this.organisationForm.value.organisationType;
      let data: { idUser: number; typeStructure: string } = {
        idUser: this.utilisateur.idUser,
        typeStructure: this.selectedType
      }
      this.securityService.clearSecurityUser();
      this.organisationService.putStructure(data).subscribe(value => {
        if (this.selectedType == 'service') {
          this.navigationService.relativeNavigateTo(NavigationEnum.ORGANISATION_SERVICE);
        }else {
          this.navigationService.relativeNavigateTo(NavigationEnum.ORGANISATION_STRUCTURE);
        }
      });
  }

  organisationType(){
    return this.organisationForm.get('organisationType').value
  }
}
