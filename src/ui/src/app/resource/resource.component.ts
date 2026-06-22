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
import { User } from '../shared/models/user';
import { UserService } from '../shared/services/userService';

@Component({
  selector: 'app-resource',
  templateUrl: './resource.component.html',
  styleUrls: ['./resource.component.scss']
})
export class ResourceComponent implements OnInit {
  
  user: User;

  constructor(private userService : UserService,
        private securityService: SecurityService,
  ) { }

  ngOnInit(): void {
    this.user = this.securityService.getConnectedUser();
  }

  isProfessionalUser(): boolean {
    return this.userService.isProfessionalUser(this.user);
  }

  isChildUser(): boolean {
    return this.userService.isChildUser(this.user);
  }
}
