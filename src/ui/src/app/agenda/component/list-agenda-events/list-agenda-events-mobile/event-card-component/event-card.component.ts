// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, Output} from '@angular/core';
import {EventInput} from "@fullcalendar/core";
import {AgendaUtilsService} from "../../../../service/agendaUtilsService";
import {AuthentificationService} from "../../../../../shared";

@Component({
  selector: 'app-event-card-component',
  templateUrl: './event-card.component.html',
  styleUrl: './event-card.component.scss'
})
export class EventCardComponent {
  @Input() event: EventInput;
  @Input() isDekstopView: boolean;
  isExpanded = false;

  @Output() editEventSignal = new EventEmitter<void>;
  @Output() deleteEventSignal = new EventEmitter<EventInput>();
  isDeleteConfirmation: boolean;

  constructor(
      private agendaUtilsService: AgendaUtilsService,
      private authentificationService: AuthentificationService,
  ){
  }

  toggleExpand(): void {
    this.isExpanded = !this.isExpanded;
  }

  getBadgeEvent(event: EventInput) {
    return this.agendaUtilsService.getBadgeEvent(event);
  }

  getAgendaCategory(event: EventInput) {
    return this.agendaUtilsService.getAgendaCategory(event);
  }

  getDateLabel(event: EventInput) {
    return this.agendaUtilsService.getDateLabel(event);
  }

  hasExtendsProp() {
    return this.event.extendedProps.description != null || this.event.url != null;
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  toogleDeleteConfirmation(){
    this.isDeleteConfirmation = !this.isDeleteConfirmation;
  }

  deleteEvent() {
    this.deleteEventSignal.emit(this.event);
  }
}
