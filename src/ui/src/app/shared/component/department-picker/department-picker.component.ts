// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit} from '@angular/core';
import { AdminService } from 'src/app/admin/service/admin.service';
import { Department } from 'src/app/shared/models/department-dto';
import { SecurityService } from '../../../../security/service/oauth-security.service';
import { UtilsService } from '../../services/utils.service';
import { UserService } from '../../services/userService';
import { Router } from '@angular/router';

@Component({
  selector: "app-admin-department-picker",
  templateUrl: "./department-picker.component.html",
  styleUrl: "./department-picker.component.scss",
})
export class AdminDepartmentPickerComponent implements OnInit {
  
  departments : Department[];
  departmentCode: string;
  selectedCode: string;

  constructor(private adminService : AdminService,
    private securityService : SecurityService,
    private utilsService: UtilsService,
    private router: Router,
    private userService: UserService
  ) {} 

  ngOnInit() {
     const user = this.securityService.getConnectedUser();
     if (user) {
      this.departmentCode = user.departmentCode;
      this.selectedCode = user.departmentCode;
      this.adminService.getDepartmentsEnabled().subscribe((departments : Department[]) => {
        this.departments = departments;
      });
    }
  }

  chooseDepartment() {
    this.utilsService.showSpinner();
    this.adminService.changeUserDepartment(this.selectedCode).subscribe({
      next: () => {
        this.departmentCode = this.selectedCode;
        this.securityService.reloadUser().subscribe({
          next: () => {
            this.userService.publishUser();
            this.utilsService.hideSpinner();
            this.router.navigate(['/']);
          }
        });
      },
      error: (e) => {
        console.error(e);
        this.selectedCode = this.departmentCode;
        this.utilsService.hideSpinner();
      },
    });
  }
}
