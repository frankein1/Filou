// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, Output} from '@angular/core';
import {EventInput} from "@fullcalendar/core";
import {AgendaUtilsService} from "../../../service/agendaUtilsService";
import {AuthentificationService} from "../../../../shared";
import {TagColor, TagSize} from "../../../../shared/constants/tag.enum";
import {LinkLogo, LinkSize, LinkVariant} from "../../../../shared/constants/link.enum";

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

  getAgendaCategory() {
    return this.agendaUtilsService.getAgendaCategory(this.event);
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

  getColorFromEvent() {
    const category = this.agendaUtilsService.getColorFromEvent(this.event);
    switch (category){
      case 'ase':
        return TagColor.PURPLE;
      case 'visit':
        return TagColor.YELLOW;
      case 'health':
        return TagColor.GREEN1;
      case 'administrative':
        return TagColor.BLUE;
      case 'schooling':
        return TagColor.PINK;
      default:
        return TagColor.ORANGE;
    }
  }

  protected readonly TagSize = TagSize;
    protected readonly LinkSize = LinkSize;
    protected readonly LinkVariant = LinkVariant;
    protected readonly LinkLogo = LinkLogo;
}
