// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit} from '@angular/core';
import { AdminService } from '../../service/admin.service';
import { PermissionLevelSummary, PermissionProfileSummary, PermissionSummary } from '../../../shared/models/permission-dto';
import { Profile } from 'src/app/shared/models/user';
import { Department } from 'src/app/shared/models/department-dto';

@Component({
  selector: "app-admin-permissions",
  templateUrl: "./admin-permissions.component.html",
  styleUrl: "./admin-permissions.component.scss",
})
export class AdminPermissionsComponent implements OnInit {
  
  permissionSummary: PermissionSummary;
  departments : Department[];
  departmentId: number;

  constructor(
    private adminService : AdminService
  ) {} 

  ngOnInit() {
    this.departmentId = 0;
    this.adminService.getDepartmentsWithPermissions().subscribe((departments : Department[]) => {
      this.departments = departments;
    });
    this.reloadDepartment();
  }

  getPermissions(permProfileSummary : PermissionProfileSummary, profile : Profile) : PermissionLevelSummary{
    return permProfileSummary.mapRightLevels[profile.code];
  }

  reloadDepartment() {
    this.adminService.getPermissionsSummary(this.departmentId).subscribe((permissionSummary : PermissionSummary) => {
      this.permissionSummary = permissionSummary;
    });
  }
}
