// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, Output} from '@angular/core';
import {EventInput} from "@fullcalendar/core";
import {format} from "date-fns";
import {fr} from "date-fns/locale";
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import { AgendaService } from '../../service/agendaService';
import { EventDetailsModalComponent } from '../event-details-modal-component/event-details-modal-component';

@Component({
  selector: 'app-list-agenda-events-mobile',
  templateUrl: './list-agenda-events-mobile.component.html',
  styleUrl: './list-agenda-events-mobile.component.scss'
})
export class ListAgendaEventsMobileComponent {
  events: EventInput[];
  @Input() isDesktopView: boolean = false;
  @Output() deleteEventSignal = new EventEmitter<EventInput>();

  constructor(
      private modalService: NgbModal,
      private agendaService: AgendaService
  ) {
  }

  ngOnInit() {
    this.events = this.agendaService.getCurrentEventListFromDayClicked();
    //focus si le evénement changent
    this.agendaService.currentEventsOnSelectedDate.subscribe((events: EventInput[]) => {
        this.events = events;
    });

    document.addEventListener('click', (event) => this.handleClickOutside(event));

  }

  eventsToProcess() {
    return this.events.length > 0;
  }

  generateMobileEventDate() {
    if(!this.eventsToProcess()) return;
    const event = this.events[0]; //peut-importe l'index, les dates sont les mêmes (car même jour)
    let eventDate: Date;

    // Vérifie le type et convertit si nécessaire
    if (typeof event.start === 'string') {
      eventDate = new Date(event.start);
    } else if (event.start instanceof Date) {
      eventDate = event.start;
    } else {
      throw new Error('Format de date invalide');
    }

    return format(eventDate, 'EEEE d MMMM', { locale: fr }); // Ex : "Lundi 17"
  }

  generateDesktopEventDate() {
    if (!this.eventsToProcess()) return;
    const event = this.events[0]; // peu importe l'index, les dates sont les mêmes (car même jour)
    let eventDate: Date;

    // Vérifie le type et convertit si nécessaire
    if (typeof event.start === 'string') {
      eventDate = new Date(event.start);
    } else if (event.start instanceof Date) {
      eventDate = event.start;
    } else {
      throw new Error('Format de date invalide');
    }

    // Formater la date au format "Lundi 17 octobre 2024"
    const options: Intl.DateTimeFormatOptions = {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    };
    const formattedDate = eventDate.toLocaleDateString('fr-FR', options);

    return formattedDate;
  }

  openEventDetails(event: EventInput) {
    if(this.isDesktopView){return;}
    const modalRef = this.modalService.open(EventDetailsModalComponent, { size: 'lg' });
    modalRef.componentInstance.event = event;
    modalRef.componentInstance.deleteEventSignal.subscribe((event: EventInput) => {
      this.deleteEvent(event);
      //this.closeModal();
    });

  }

  closeModal() {
    const modalElement = document.querySelector('.modal-dialog');
    if (modalElement) {
      modalElement.classList.remove('modal-slide-in-right');
      modalElement.classList.add('modal-slide-out-right');
      setTimeout(() => {
        this.modalService.dismissAll();
      }, 200); // doit matcher la durée de l'animation
    } else {
      this.modalService.dismissAll();
    }

    //on ferme le modal et on vide la liste d'événements
    this.agendaService.setCurrentEventListFromDayClicked([]);
  }

  deleteEvent(event: EventInput) {
    this.deleteEventSignal.emit(event);
  }

  private handleClickOutside(event: Event) {
    const modal = document.getElementsByClassName('modal-content')[0] as HTMLElement;
    // Vérifie si le clic est à l'extérieur de la modal (solution pas stable)
    if (modal && !modal.contains(event.target as Node)) {
      //action
    }
  }
}
