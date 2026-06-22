// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import { DisplayService } from 'src/app/layouts/services/display.service';
import { SecurityService } from '../../../security/service/oauth-security.service';
import { EnvService } from '../../shared/services/env.service';
import {LinkSize, LinkVariant} from "../../shared/constants/link.enum";
import {Router} from "@angular/router";
import {NavigationService} from "../../shared/services/navigation.service";
import {NavigationEnum} from "../../shared/constants/navigation.enum";

@Component({
  selector: 'app-footer',
  templateUrl: './footer.component.html',
  styleUrls: ['./footer.component.scss']
})
export class FooterComponent {

  public uiVersion: string;
  public backendVersion: string;

  constructor(private securityService: SecurityService, private displayService: DisplayService, private envService: EnvService, private navigationService: NavigationService) {
    this.uiVersion = this.envService.uiVersion;
    this.backendVersion = this.envService.backendVersion;
  }

  get isAuthenticated(): boolean {
    return this.securityService.isUserAuthenticated();
  }


  protected readonly LinkVariant = LinkVariant;
  protected readonly LinkSize = LinkSize;
}
