// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ProfileService } from 'src/app/profile/service/profile.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { ChildService } from '../child/service/child.service';
import { UtilsService } from '../shared';
import { PermissionService } from './permission.service';
import { ChildUserPermission, ChildUserPermissionResponse, Permission, PermissionGroup, PermissionOption, UserPermission } from '../shared/models/permission-dto';
import { ToastService } from '../shared/services/toast.service';

@Component({
  selector: 'app-permission',
  templateUrl: './permission.component.html',
  styleUrls: ['./permission.component.scss']
})
export class PermissionComponent implements OnInit {

  childrenPermission: ChildUserPermission[] = [];
  filterText: string;
  permissionGroups: PermissionGroup[];
  selectOptions: PermissionOption[];
  isShowInfo = true;
  mapPermLevelIcons: { [key: number]: string } = {
      0: "icon-locked",
      1: "icon-view",
      2: "icon-edit",
      3: "icon-edit-delete",
    };
    
  constructor(private profileService: ProfileService,
        private utilsService: UtilsService,
        private permissionService: PermissionService,
        private childService : ChildService,
        private securityService: SecurityService,
        private toastService: ToastService,
        private router: Router
  ) { }

  ngOnInit() {
    this.buildSelectOptions();
    this.loadPermissions();
  }

  loadPermissions() {
    this.utilsService.showSpinner();
    this.permissionService.getChildrenPermission().subscribe((childrenPermissionResponse: ChildUserPermissionResponse) => {
      this.permissionGroups = childrenPermissionResponse.permissionGroups;
      childrenPermissionResponse.childUserPermissions.forEach(childPermission => {
        childPermission.userPermissions.forEach(userPermission => {
          userPermission.permissionGroups.forEach(permGroup => {
            this.selectPermission(permGroup, permGroup.maxUserLevel);
          });
        });
        childPermission.userPermissionsOriginal = JSON.stringify(childPermission.userPermissions);
      });
      this.childrenPermission = childrenPermissionResponse.childUserPermissions;
      this.utilsService.hideSpinner();
    });
  }

  hideInfoMessage(){
    this.isShowInfo = false;
  }
  
  isPermOptionDisabled(permGroup: PermissionGroup, level : number) {
    return level > permGroup.maxProfileLevel;
  }

  selectPermission(permissionGroup : PermissionGroup, level : number, childPermission: ChildUserPermission = null) {
    if (!this.isPermOptionDisabled(permissionGroup, level)) {
      permissionGroup.maxUserLevel = level;
      permissionGroup.icon = this.mapPermLevelIcons[level];
      if (childPermission) {
        childPermission.isDirty = true;
      }
    }
  }

  buildSelectOptions() {
    this.selectOptions =  [
      { level: 3, icon: this.mapPermLevelIcons[3], title: 'Édition et suppresion', text: 'Actions possibles : Modifier, ajouter, télécharger, supprimer' },
      { level: 2, icon: this.mapPermLevelIcons[2], title: 'Édition', text: 'Actions possibles : Modifier, ajouter, télécharger' },
      { level: 1, icon: this.mapPermLevelIcons[1], title: 'Consultation', text: 'Actions possibles : Consulter, télécharger' },
      { level: 0, icon: this.mapPermLevelIcons[0], title: 'Accès désactivé', text: 'Aucune action possible' },
    ];
  }

  toggleVisibility(childPermission: ChildUserPermission) {
    childPermission.visible = !childPermission.visible;
    if (!childPermission.visible) {
      childPermission.isModificationMode = false;
      childPermission.userPermissions = JSON.parse(childPermission.userPermissionsOriginal);
    }     
  }

  enterModifyMode(childPermission: ChildUserPermission) {
    childPermission.isModificationMode = !childPermission.isModificationMode;
    if (childPermission.isModificationMode) {
      childPermission.isDirty = false;
    }
  }

  getName(childPermission: ChildUserPermission , permGroup: PermissionGroup, user : UserPermission) {
    return permGroup.groupCode + "_" + childPermission.child.childId + "_" + user.idUser;
  }

  hasUserPermission(permission: Permission, permissions: string[], type: string) : boolean {
    return permissions.includes(permission.code + '_' + type);
  }

  get filteredChildren(): ChildUserPermission[] {
    let childrenPermission = this.childrenPermission;
    if (this.filterText) {
      return childrenPermission.filter(childPerm => 
        childPerm.child.person.firstName.toLowerCase().includes(this.filterText.toLowerCase()) ||
        childPerm.child.person.lastName.toLowerCase().includes(this.filterText.toLowerCase()));
    }
    return childrenPermission;
  }

  savePermissions(childPermission: ChildUserPermission) {
    this.utilsService.showSpinner();
    this.permissionService.saveChildUserPermissions(childPermission).subscribe(
      { next: () => {
        childPermission.isDirty = false;
        childPermission.isModificationMode = false;
        childPermission.userPermissionsOriginal = JSON.stringify(childPermission.userPermissions);
        this.utilsService.hideSpinner();
        this.toastService.success("Droits enregistrés avec succès");
      }, error: () => {
        this.toastService.error("Erreur pendant l'enregistrement des droits");
        this.utilsService.hideSpinner();
      }
    });
  }
}
