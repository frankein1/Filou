// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { AfterViewInit, Component, ElementRef, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { UserProfile, User } from "../../shared/models/user";
import { AuthentificationService, UtilsService } from 'src/app/shared';
import { ChildService } from 'src/app/child/service/child.service';
import { MenuEntryDto } from 'src/app/shared/models/menu-dto';
import { UserService } from 'src/app/shared/services/userService';
import {  Subscription } from "rxjs";
import { RefreshService } from "../../organisation/service/refresh.service";
import { AutonomyService } from "../../autonomie/service/autonomie.service";
import { NotificationService } from 'src/app/notification/service/notification.service';
import {NavigationEnum} from "../../shared/constants/navigation.enum";
import {NavigationService} from "../../shared/services/navigation.service";

@Component({
  selector: 'app-left-menu',
  templateUrl: './left-menu.component.html',
  styleUrls: ['./left-menu.component.scss']
})
export class LeftMenuComponent implements OnInit, AfterViewInit {
  excludedRoles = ['YOUNG', 'YOUNG_ADULT'];
  static assetsPath = "assets/images/menu/";

  user: User;
  hoverEnfants: boolean = false;
  subscription!: Subscription;
  url: string;
  @Output() menuClosed = new EventEmitter<void>();
  @Input() isShowLogo: boolean = true;
  notificationCount = 0;
  notificationInitDone = false;
  
  menuList: MenuEntryDto[] = [
    { code: 'home', label: 'Accueil', icon: 'house', route: NavigationEnum.HOME, permissionGroup: 'CHILD_HOME', needChildSelected: true, type: 'CHILD' },
    { code: 'profil', label: 'Profil', icon: 'person', route: NavigationEnum.PROFILE, permissionGroup: 'CHILD_PROFILE', needChildSelected: true, type: 'CHILD' },
    { code: 'souvenir', label: 'Souvenirs', icon: 'camera', route: NavigationEnum.SOUVENIRS, permissionGroup: 'SOUVENIR', needChildSelected: true, type: 'CHILD' },
    { code: 'document', label: 'Documents', icon: 'file', route: NavigationEnum.DOCUMENT, permissionGroup: 'DOCUMENT', needChildSelected: true, type: 'CHILD' },
    { code: 'agenda', label: 'Agenda', icon: 'calendar', route: NavigationEnum.AGENDA, permissionGroup: 'AGENDA', needChildSelected: true, type: 'CHILD' },
    { code:'contacts', label: 'Répertoire', icon: 'smartphone', route: NavigationEnum.CONTACTS, permissionGroup: 'CONTACTS', needChildSelected : true},
    { code: 'child-list', label: 'Enfants', icon: 'person', route: NavigationEnum.CHILD, permissionGroup: 'CHILD_LIST', needChildSelected: false, type: 'USER' },
    { code: 'permissions', label: 'Droits', icon: 'permission', route: NavigationEnum.PERMISSIONS, permissionGroup: 'PERMISSIONS', needChildSelected: false, type: 'USER' },
    { code: 'autonomy', label: 'Autonomie', icon: 'book', route: NavigationEnum.AUTONOMY, permissionGroup: 'AUTONOMY', needChildSelected: false, type: 'USER_CHILD' },
    { code: 'organisation', label: 'Organisation', icon: 'bed', route: NavigationEnum.ORGANISATION, permissionGroup: 'STRUCTURE', needChildSelected: false, type: 'USER' },
    { code: 'notif', label: 'Notification', icon: 'notification', route: NavigationEnum.NOTIFICATION, permissionGroup: 'NOTIFICATIONS', needChildSelected: false, type: 'USER_CHILD' },
    { code: 'admin', label: 'Administration', icon: 'admin', route: NavigationEnum.ADMIN, permissionGroup: 'ADMIN', needChildSelected: false, type: 'USER' }
  ];
  hoverAutonomie: boolean;

  constructor(private router: Router,
    private securityService: SecurityService,
    private navigationService: NavigationService,
    private userService: UserService,
    private refreshService: RefreshService,
    private childService: ChildService,
    private autonomieService: AutonomyService,
    private authentificationService: AuthentificationService,
    private utilsService: UtilsService,
    private notificationService: NotificationService,
    public el: ElementRef
  ) { }

  get filteredMenuList() {
    return this.menuList.filter(menuEntry => {
      if (!this.authentificationService.hasPermissionGroup(this.user, menuEntry.permissionGroup)) {
        return false;
      }
      if (menuEntry.code === 'autonomy') {
        return this.canShowAutonomyMenu();
      }
      else  if (menuEntry.code === 'notif') {
        return !this.isChildSelected() || this.isAnyYoungProfile();
      }
      else if (menuEntry.needChildSelected != this.isChildSelected()) {
        return false;
      }
      else if (menuEntry.code === 'document'){
        return this.canShowDocumentMenu();
      }
      return true;
    });
  }

  private isAnyYoungProfile(){
    return this.isProfile(UserProfile.Young) || this.isProfile(UserProfile.YoungAdult);
  }

  private canShowAutonomyMenu() {
    if(this.isChildSelected() && !this.isFormToAnswer()){
      return false;
    }
    if(!this.authentificationService.userHasAnyPermission(["AUTONOMY_MANAGE_VIEW", "AUTONOMY_LIST_VIEW"])){
      return false;
    }
    return true;
  }

  private canShowDocumentMenu() {
    return this.authentificationService.userHasAnyPermission([
      "DOC_ADMINISTRATIVE_VIEW", "DOC_ASE_VIEW",
      "DOC_EDUCATION_VIEW", "DOC_HEALTH_VIEW",
      "DOC_LEGAL_VIEW", "DOC_OTHER_VIEW"]);
  }

  ngOnInit(): void {
    this.initInfosUser();
    this.initMenuEntries();
    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.url = event.urlAfterRedirects;
      }
      if (!this.url && this.router.url) {
        this.url = this.router.url;
      }
    });
    this.subscription = this.refreshService.refresh$.subscribe(() => {
      this.initInfosUser();
    });
  }

  initMenuEntries() {
    this.menuList.forEach(menuEntry => {
      if (menuEntry.code === 'organisation') {
        if (this.user.structureType === "STRUCTURE") {
          menuEntry.label = "Structure";
        } else {
          menuEntry.label = "Service";
        }
      }
    });
  }

  isFormToAnswer() {
    return this.user?.formToAnswer && this.childService.getSelectedChidId() != null;
  }

  ngOnDestroy() {
    this.subscription.unsubscribe();
  }

  isRouteActive(route: string): boolean {
    return this.router.url.startsWith(route);
  }

  mouseLeave(menuEntry: MenuEntryDto) {
    menuEntry.hover = false;
  }

  mouseEnter(menuEntry: MenuEntryDto) {
    menuEntry.hover = true;
  }

  getIconMenuEntry(menuEntry: MenuEntryDto): string {
    let iconPath = LeftMenuComponent.assetsPath + menuEntry.icon;
    if (this.isRouteActive(menuEntry.route)) {
      iconPath += '-solid.svg'
    } else {
      iconPath += '-outline.svg';
    }
    return iconPath;
  }

  public isProfile(profileCode: string): boolean {
    return this.authentificationService.isUserWithProfile(profileCode, this.user);
  }

  initInfosUser() {
    this.userService.user$.subscribe(user => {
      this.user = user;
      if (this.user && !this.notificationInitDone) {
        this.notificationInitDone = true;
        this.notificationService.getUnreadNotificationCount(this.user.idUser).subscribe(data => {
          this.notificationCount = data;
        });
      }
    });
    this.userService.publishUser();
  }

  isChildSelected(): boolean {
    return this.childService.isChildSelected();
  }

  closeMenu() {
    this.menuClosed.emit();
  }
  logout() {
    this.utilsService.showSpinner();
    return this.securityService.logout();
  }
  isActive(baseRoute: string): boolean {
    return this.router.url.startsWith(baseRoute);
  }
  goBackToChildren(): void {
    this.childService.clearChildId();
    this.utilsService.showSpinner();
    this.securityService.reloadUser().subscribe({
      next: (user) => {
        this.userService.publishUser();
        this.utilsService.hideSpinner();
        this.navigationService.relativeNavigateTo(NavigationEnum.CHILD);
      }
    });
  }

  getRole(): string | undefined {
    return this.user?.actorType != null ? this.user?.actorType : this.user?.profile?.label;
  }

  isExcludedRole(): boolean {
    return this.excludedRoles.some(role => this.isProfile(role));
  }

  isDisplayMenu(permission: string): boolean {
    return (this.isChildSelected() || this.isExcludedRole()) &&
      this.authentificationService.userHasPermission(permission);
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  ngAfterViewInit(): void {
    this.initInfosUser();
  }

  hasPermissionChangeDepartment(){
    return this.userHasPermission("CHANGE_DEPARTMENT");
  }


}
