// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, Output} from '@angular/core';
import {EventDetail} from "../../../dto/events.interface";
import {TagColor, TagSize} from "../../../../shared/constants/tag.enum";
import {LinkLogo, LinkSize, LinkVariant} from "../../../../shared/constants/link.enum";

@Component({
  selector: 'app-life-path-event-card',
  templateUrl: './life-path-event-card.component.html',
  styleUrl: './life-path-event-card.component.scss'
})
export class LifePathEventCardComponent {
  @Input() eventDetails: EventDetail;
  @Input() index: number;
  @Input() isInProceduresToCome: boolean
  @Input() eventType: string;

  @Output() openEditEventModal = new EventEmitter<EventDetail>();
  @Output() openDeleteModal = new EventEmitter<{ eventId: number, typeEvent: string, eventName: string }>();

  collapsed: boolean = true;

  toggleCollapse() {
    this.collapsed = !this.collapsed;
  }

  isCollapsed(): boolean {
    return this.collapsed;
  }

  onEdit() {
    this.openEditEventModal.emit(this.eventDetails);
  }

  onDelete() {
    this.openDeleteModal.emit({ eventId: this.eventDetails.eventId, typeEvent: this.eventDetails.typeEvent, eventName: this.eventDetails.eventName });
  }

  canCollapsed() {
    switch (this.eventDetails.typeEvent) {
      case 'Événement':
            return this.eventDetails.link != null || this.eventDetails.deletable === true;
      case 'Démarche':
            return this.eventDetails.comment != null || this.eventDetails.link != null || this.eventDetails.deletable === true;
        default:
            return false;
    }
  }

  protected readonly TagColor = TagColor;
  protected readonly TagSize = TagSize;

  get tagDemarcheColor(): TagColor {
    switch (this.eventDetails.category) {
      case 'Administrative':
        return TagColor.BLUE;
      case 'Santé':
        return TagColor.GREEN1;
      default:
        return TagColor.BLUE;
    }
  }

  get tagEventColor(): TagColor {
    switch (this.eventDetails.category) {
      case 'Santé':
        return TagColor.GREEN1;
      default:
        return TagColor.BLUE;
    }
  }

  get tagLieuDeVieColor(): TagColor {
    switch (this.eventDetails.category) {
      case 'Foyer':
        return TagColor.PURPLE;
      default:
        return TagColor.BLUE;
    }
  }

    protected readonly LinkLogo = LinkLogo;
  protected readonly LinkSize = LinkSize;
  protected readonly LinkVariant = LinkVariant;
}
