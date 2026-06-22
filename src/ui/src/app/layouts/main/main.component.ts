// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, HostListener, OnInit, ViewChild } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { NavigationEnd, Router } from '@angular/router';
import { UserProfile } from "../../shared/models/user";
import { SecurityService } from '../../../security/service/oauth-security.service';
import { AuthentificationService } from 'src/app/shared';
import { LeftMenuComponent } from '../left-menu/left-menu.component';
import { AutonomyService } from "../../autonomie/service/autonomie.service";
import { NavigationEnum } from 'src/app/shared/constants/navigation.enum';
import { NavigationService } from 'src/app/shared/services/navigation.service';
import { IdleService } from 'src/boot/services/idle.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-main',
  templateUrl: './main.component.html',
  styleUrls: ['./main.component.scss']
})
export class MainComponent implements OnInit {
  isMenuCollapsed = true;
  isHeaderActive: boolean = true;
  @ViewChild('menu') menuComponent?: LeftMenuComponent;
  @ViewChild('burgerButton') buttonRef!: ElementRef;
  private subscriptions = new Subscription();

  constructor(
    private translateService: TranslateService,
    private securityService: SecurityService,
    private authentificationService: AuthentificationService,
    private autonomieService: AutonomyService,
    private router: Router,
    private navigationService: NavigationService,
    private idleService: IdleService
  ) {
    this.translateService.setDefaultLang('fr');
    this.translateService.use('fr');

    this.router.events.subscribe((event) => {
      if (event instanceof NavigationEnd) {
        //Autonomy service is used to check if the autonomy is active
        this.autonomieService.isAutonomyActive.subscribe(value => {
          if (this.navigationService.routeContains(NavigationEnum.AUTONOMY_WATCH) ||
            this.navigationService.routeContains(NavigationEnum.AUTONOMY_INTRO) ||
            this.navigationService.routeContains(NavigationEnum.AUTONOMY_ANSWERS) ||
            this.navigationService.routeContains(NavigationEnum.AUTONOMY_RECAP)
          ) {
            this.isHeaderActive = false;
          }
          else {
            this.isHeaderActive = true;
          }
        });
      }
    });

    this.subscriptions.add(
      this.idleService.onIdleStart$.subscribe(() => {
        this.securityService.logout();
      })
    );
  }

  @HostListener('document:visibilitychange', [])
  handleVisibilityChange(): void {
    if (document.visibilityState === 'visible') {
      console.debug("User comes back to application tab so refresh token to in case current user changed")
      this.securityService.silentRefresh();
    }
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent) {
    const clickedInsideMenu = this.menuComponent?.el?.nativeElement?.contains(event.target);
    const clickedOnButton = this.buttonRef?.nativeElement?.contains(event.target);
    if (!clickedInsideMenu && !clickedOnButton) {
      this.closeMenu();
    }
  }

  ngOnInit() {
  }

  toggleMenu() {
    this.isMenuCollapsed = !this.isMenuCollapsed;
  }
  closeMenu() {
    this.isMenuCollapsed = true;
  }

  isFooterVisible(): boolean {
    if (!this.isHeaderActive) {
      return false;
    }
    else {
      return this.isNotManagerOrIsOtherRole();
    }
  }

  isShowMenu(): boolean {
    return this.securityService.getConnectedUser() != null && this.isNotManagerOrIsOtherRole() && this.isHeaderActive && this.isValidateCgu();
  }

  isNotManagerOrIsOtherRole(): boolean {
    const user = this.securityService.getConnectedUser();
    const isManager = this.authentificationService.isUserWithProfile(UserProfile.ManagerStructure, user);
    return (isManager && user.structureType !== null) || !isManager;
  }

  isValidateCgu() {
    const user = this.securityService.getConnectedUser();
    return user?.cguValidationDate !== null;
  }

  @HostListener('window:resize', ['$event'])
  onResize(event: Event) {
    const width = window.innerWidth;
    if (width >= 1440) {
      this.isMenuCollapsed = true;
    }
  }

  isCustomPageBehavior() {
    return this.router.url.includes('autonomie') || this.router.url.includes('agenda');
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }
}
