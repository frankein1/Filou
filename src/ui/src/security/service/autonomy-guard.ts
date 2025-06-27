// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from '@angular/core';
import {CanActivate, Router} from '@angular/router';
import {ChildService} from 'src/app/child/service/child.service';
import {AuthentificationService} from 'src/app/shared';
import {NavigationService} from "../../app/shared/services/navigation.service";
import {NavigationEnum} from "../../app/shared/constants/navigation.enum";

@Injectable({
  providedIn: 'root'
})
export class AutonomyGuard implements CanActivate {

  constructor(private router: Router,
    private childService: ChildService,
    private navigationService : NavigationService,
    private authentificationService: AuthentificationService
  ) { }

  canActivate(): boolean {
    const condition = this.shouldRedirectOnChildrenList();

    if(condition == null){
      this.navigationService.relativeNavigateTo(NavigationEnum.ERROR);
      return;
    }
    if (condition) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_CHILD_LIST, { isChildSelected: this.isChildSelected() });
      return;
    } else {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_LIST_ANSWERS);
      return;
    }
  }

  private shouldRedirectOnChildrenList() {
    return this.userHasPermission('AUTONOMY_MANAGE_VIEW');
  }

  isChildSelected() : boolean {
    return this.childService.isChildSelected();
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }
}