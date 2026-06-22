// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { AfterViewInit, Component, ElementRef, Input, QueryList, Renderer2, ViewChildren } from '@angular/core';
import { Router } from '@angular/router';
import { EventService } from 'src/app/profile/service/event.service';
import { UtilsService } from 'src/app/shared';
import { EventHomeDto } from 'src/app/shared/models/event-home-dto';
import { ProfileType, User } from 'src/app/shared/models/user';
import { ToastService } from 'src/app/shared/services/toast.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";
import { ChildService } from 'src/app/child/service/child.service';

@Component({
  selector: 'app-home-event',
  templateUrl: './home-event.component.html',
  styleUrl: './home-event.component.scss'
})
export class HomeEventComponent implements AfterViewInit {

  @ViewChildren('card') cards!: QueryList<ElementRef>;

  @Input() user: User;
  procedures: EventHomeDto[];
  appointments: EventHomeDto[];
  noRightMessage: string = '';

  constructor(
    private utilsService: UtilsService,
    private eventService: EventService,
    private router: Router,
    private toastService: ToastService,
    private securityService: SecurityService,
    private el: ElementRef,
    private renderer: Renderer2,
    private navigationService: NavigationService,
    private childService: ChildService
  ) {}


  ngOnInit() {
    this.initInfosUser();
    this.getLastEvents();
    this.getsLastAppointments();
    this.buildMessage();
  } 

  ngAfterViewInit() {
    this.cards.changes.subscribe(() => {
      this.adjustTextLength();
    });
    this.adjustTextLength();
  }

  adjustTextLength() {
    this.cards.forEach((card: ElementRef) => {
      const badge = card.nativeElement.querySelector('.badge');
      // const button = card.nativeElement.querySelector('.button-show-all');
      const title = card.nativeElement.querySelector('.title');

      if (badge && title) {
        const availableWidth = card.nativeElement.clientWidth - badge.clientWidth - 60; // 60 for padding/margin
        const maxLength = Math.floor(availableWidth / 8); // Approximate character width
        const procedureTitle = title.textContent || '';
        title.textContent = this.truncateText(procedureTitle, maxLength);
      }
    });
  }

  getLastEvents() {
    if (this.hasTimelineRight()) {
      this.utilsService.showSpinner();
      this.eventService.getLastProcedures().subscribe({
        next: (procedures) => {
          this.procedures = procedures;
          this.utilsService.hideSpinner();
        },
        error: (e) => {
          console.error(e);
          this.utilsService.hideSpinner();
        }
      });
    }
  }

  getsLastAppointments() {
    if (this.hasCalendarRight()) {
      this.utilsService.showSpinner();
      this.eventService.getLastAppointments().subscribe({
        next: (appointments) => {
          this.appointments = appointments;
          this.utilsService.hideSpinner();
        },
        error: (e) => {
          console.error(e);
          this.utilsService.hideSpinner();
        }
      });
    }
  }

  showAllEvents() {
    this.navigationService.relativeNavigateTo(NavigationEnum.PROFILE_PARCOURS);
  }

  showCalendar() {
    this.navigationService.relativeNavigateTo(NavigationEnum.AGENDA);
  }

  initInfosUser() {
    return  this.securityService.getAndLoadConnectedUser(false).subscribe(user => {
      this.user = user;
    })
  }

  truncateText(text: string, maxLength: number): string {
    if (text.length > maxLength) {
      return text.substring(0, maxLength) + '...';
    }
    return text;
  }

  buildMessage(){
    this.noRightMessage = this.childService.isRoleChild(this.user) ?
      "Pour accéder à cette partie, contacte ton référent" :
      "Pour accéder à cette partie, contactez le référent de l'enfant";
  }

  hasTimelineRight(){
    const permissions = ['TIMELINE_VIEW','TIMELINE_EDIT']
    return this.user.permissions.some(permission => permissions.includes(permission));
  }

  hasCalendarRight(){
    return this.user.permissionsGroups.includes("AGENDA");
  }
}
