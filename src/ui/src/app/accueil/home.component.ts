// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import { ProfileData } from 'src/app/profile/dto/profile.interface';
import { ProfileService } from 'src/app/profile/service/profile.service';
import { User } from 'src/app/shared/models/user';
import { UtilsService } from '../shared';
import { DocumentDto } from '../shared/models/document-dto';
import {Params, Router} from '@angular/router';
import { ChildService } from '../child/service/child.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import {NavigationEnum} from "../shared/constants/navigation.enum";
import {NavigationService} from "../shared/services/navigation.service";
import {ToastService} from "../shared/services/toast.service";

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent {

  profileData: ProfileData;
  user: User;
  documents: DocumentDto[];
  error: boolean = false;

  constructor(private profileService: ProfileService,
        private utilsService: UtilsService,
        private childService: ChildService,
        private securityService: SecurityService,
        private navigationService: NavigationService,
        private toastService: ToastService
  ) { }

  ngOnInit() {
    this.profileService.getProfile().subscribe(
      response => {
        this.profileData = response
      }
    );
    this.initInfosUser();
  }

  initInfosUser() {
    return  this.securityService.getAndLoadConnectedUser(false).subscribe(user => {
      this.user = user;
    })
  }

  relativeNavigateTo(path: NavigationEnum, params: Params = {}): Promise<boolean> {
    return this.navigationService.relativeNavigateTo(path, {queryParams: params});
  }

  absoluteNavigateTo(path: NavigationEnum): Promise<boolean> {
    return this.navigationService.absoluteNavigateTo(path);
  }

  protected readonly NavigationEnum = NavigationEnum;

}
