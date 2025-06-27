// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, HostListener, OnInit, ViewChild } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { NavigationEnd, Router } from '@angular/router';
import { UserProfile } from "../../models/user";
import { SecurityService } from '../../../../security/service/oauth-security.service';
import { AuthentificationService } from 'src/app/shared';
import { LeftMenuComponent } from '../../../layouts/left-menu/left-menu.component';


@Component({
  selector: 'app-header-image',
  templateUrl: './header-image.component.html',
  styleUrls: ['./header-image.component.scss']
})
export class HeaderImageComponent{

}
