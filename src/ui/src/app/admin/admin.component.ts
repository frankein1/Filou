// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { ChangeDetectorRef, Component,  OnInit} from '@angular/core';
import { DropdownEntryDto } from '../shared/models/menu-dto';
import { NavigationEnd, Router } from '@angular/router';
import { AuthentificationService } from '../shared';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { filter } from 'rxjs';
import { NavigationEnum } from '../shared/constants/navigation.enum';

@Component({
  selector: 'app-admin',
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.scss'
})
export class AdminComponent implements OnInit{

  dropdownTitle : string;

   dropdownList: DropdownEntryDto[] = [
        {  id:'permissionNavItem', route: NavigationEnum.ADMIN_PERMISSIONS, label: "Permissions", permissions: ["ADMIN_RIGHTS_SUMMMARY"]},
        {  id:'childrenNavItem', route: NavigationEnum.ADMIN_CHILDREN, label: "Enfants", permissions: ["DEPARTMENT_CHILD_SEARCH"]}
      ];
      
  constructor(
    private authentificationService: AuthentificationService, 
    private router: Router) {
  }

  ngOnInit() {
    this.initDropdownList();
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)).subscribe(() => {
      this.initDropdownList();
    });
  }

  initDropdownList() {
    this.dropdownList = this.dropdownList
      .filter(entry => this.authentificationService.userHasAnyPermission(entry.permissions));
    const routePath = this.router.url;
    this.dropdownList.forEach(entry => {
      if (routePath.includes(entry.route)) {
        this.dropdownTitle = entry.label;
      }
    });
  }

}
