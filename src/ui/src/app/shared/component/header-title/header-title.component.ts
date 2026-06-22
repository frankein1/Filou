// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, HostListener, Input, OnInit, ViewChild } from '@angular/core';
import { SecurityService } from '../../../../security/service/oauth-security.service';
import { ChildService } from 'src/app/child/service/child.service';
import { User } from '../../models/user';


@Component({
  selector: 'app-header-title',
  templateUrl: './header-title.component.html',
  styleUrls: ['./header-title.component.scss']
})
export class HeaderTitleComponent implements OnInit{

  _title : string;
  fullTitle : string;
  childName: string;
  user: User;

  constructor(private childService: ChildService, 
    private securityService: SecurityService) {
  }
  
  @Input() set title(value: string) {
    this._title = value;
    this.onTitleChanged();
  }

  ngOnInit(): void {
    this.user = this.securityService.getConnectedUser();
    this.childName = this.childService.getChildName();
    this.onTitleChanged();
  }

  onTitleChanged() {
    if (this.user && this.childService.isChildSelected() && !this.childService.isRoleChild(this.user)) {
      this.fullTitle = this._title + " de " + this.childName;
    } else {
      this.fullTitle = this._title
    }
  }
}
