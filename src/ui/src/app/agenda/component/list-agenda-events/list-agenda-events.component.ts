// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { AgendaService } from "../../service/agendaService";
import {
  AgendaInfoDto,
  AgendaEventDto,
  DateDto,
  EditEventDto
} from "../../../shared/models/all-agenda-dto";
import dayGridPlugin from '@fullcalendar/daygrid';
import interactionPlugin from '@fullcalendar/interaction';
import {ChangeDetectorRef, Component, OnInit, Renderer2} from '@angular/core';
import { NgbModal, NgbModalRef } from "@ng-bootstrap/ng-bootstrap";
import {CalendarOptions, DateInput, DatesSetArg, EventApi, EventClickArg, EventInput} from "@fullcalendar/core";
import frLocale from '@fullcalendar/core/locales/fr';
import rrulePlugin from '@fullcalendar/rrule'
import { EventDetailsModalComponent } from "./event-details-modal-component/event-details-modal-component";
import { RRule } from 'rrule';
import { EventEditionModalComponent } from "./event-edition-modal-component/event-edition-modal-component";
import { POPUP_EDITION_TYPE } from "../../../shared/constants/popup_type";
import { AuthentificationService } from "src/app/shared";
import { AgendaMobileService } from "../../service/agendaMobileService";
import { debounceTime, fromEvent } from "rxjs";
import {ListAgendaEventsMobileComponent} from "./list-agenda-events-mobile/list-agenda-events-mobile.component";

@Component({
  selector: 'app-list-agenda-events',
  templateUrl: './list-agenda-events.component.html',
  styleUrls: ['./list-agenda-events.component.scss']
})
export class ListAgendaEventsComponent implements OnInit {
  events: EventInput[] = [];
  agendas: AgendaInfoDto[];
  currentAgenda: AgendaInfoDto = undefined;
  currDateInfo: DatesSetArg;
  isMobileView: boolean = false;

  // Calendar setup
  calendarOptions: CalendarOptions = ({
    plugins: [interactionPlugin, dayGridPlugin, rrulePlugin],
    initialView: 'dayGridMonth',
    events: [],
    datesSet: this.updateEvents.bind(this),
    selectable: false,
    eventClick: (info) => {
      info.jsEvent.preventDefault();
      const boundFunction = this.handleEventClick.bind(this);
      boundFunction(info);
    },
    eventDidMount: (info) => {
      info.el.id = info.event.id;

      // Apply conditional masking
      if (!this.userHasPermission('AGENDA_VIEW')) {
        this.renderer.addClass(info.el, 'fc-event-masked');
      } else {
        this.renderer.removeClass(info.el, 'fc-event-masked');
      }
    },
    eventsSet: this.handleEvents.bind(this),
    firstDay: 1,
    //Calendar personalization
    customButtons: this.userHasPermission('AGENDA_EDIT') ? {
      addEvent: {
        text: 'Ajouter un événement',
        click: (eventInfo) => {
          const modalRef = this.modalService.open(EventEditionModalComponent, {
            backdrop: false, // Pas d'arrière-plan pour permettre de voir le calendrier
            windowClass: 'custom-modal-position', // Classe personnalisée pour le style
          });
          modalRef.componentInstance.event = new AgendaEventDto();
          modalRef.componentInstance.POPUP_EDITION_TYPE.CREATE;
          // Écoutez l'événement `eventAdded`
          const modalComponentInstance = modalRef.componentInstance as EventEditionModalComponent;

          // Écoutez l'événement `eventAdded`
          modalComponentInstance.reloadSignal.subscribe(() => {
            this.updateEvents(this.currDateInfo);
          });
        }
      }
    } : {},
    headerToolbar: {
      left: 'prev,title,next',
      center: '',
      right: this.userHasPermission('AGENDA_EDIT') ? 'addEvent' : ''
    },
    slotLabelFormat: {
      hour: '2-digit',
      minute: '2-digit',
      hour12: false, // Format 24h (true => AM/PM)
    },
    eventTimeFormat: {
      hour: '2-digit',
      minute: '2-digit',
      hour12: false, // Format 24h (true => AM/PM)
    },
    timeZone: 'local',
    locale: frLocale,
    dayHeaderFormat: { weekday: 'long' },
    height: '100%',  // prend la hauteur du conteneur
    contentHeight: 'auto' // ajuste automatiquement le contenu
  });
  constructor(
    private agendaService: AgendaService,
    private changeDetector: ChangeDetectorRef,
    private modalService: NgbModal,
    private renderer: Renderer2,
    private authentificationService: AuthentificationService,
    private agendaMobileService: AgendaMobileService
  ) {
  }
  /*
    Function to initialize the component
    On the initialization, we get the agendas from the backend
   */
  ngOnInit() {
    this.agendaService.getAgendasName().subscribe((data: AgendaInfoDto[]) => {
      this.agendas = data;
      for (const agenda of this.agendas) {
        if (agenda.uri == "personal") { this.currentAgenda = agenda }
      }
      if (this.currentAgenda == undefined) { this.currentAgenda = this.agendas[0]; }
    });

    //la vue change
    this.agendaMobileService.isMobile.subscribe((isMobile) => {
      this.isMobileView = isMobile;
      //passage de la vue desktop a mobile (false -> true)
      if(isMobile){
        //on ferme la modale si on a cliqué sur un jour avec des events, l'autre modale version mobile s'ouvre automatiquement
        this.modalService.dismissAll();
      }
      //passage de la vue mobile a desktop (true -> false)
      else{
        //on ouvre la modale si on a cliqué sur un jour avec des events
        if(this.agendaService.getCurrentEventListFromDayClicked() != null && this.agendaService.getCurrentEventListFromDayClicked().length > 0){
          const modalRef = this.modalService.open(ListAgendaEventsMobileComponent, {
            size: 'lg',
            windowClass: 'modal-right'
          });
          modalRef.componentInstance.events = this.agendaService.getCurrentEventListFromDayClicked();
          modalRef.componentInstance.isDesktopView = true;
          //we trigger if the user delete an event from event card list
          modalRef.componentInstance.deleteEventSignal.subscribe((event: EventInput) => {
            this.deleteEvent(event);
          });
        }
      }
    });

    fromEvent(window, 'resize')
      .pipe(debounceTime(200))
      .subscribe(() => {
        //si c'est la taille mobile, on applique les triggers pour le mobile
        this.agendaMobileService.updateView();
      });

    // Subscribe to the current events on the selected date
    this.agendaService.currentEventsOnSelectedDate.subscribe((events: EventInput[]) => {
      if(events != null && events.length > 0) {
        //on clique sur un jour en version desktop
        if(!this.isMobileView) {
            const modalRef = this.modalService.open(ListAgendaEventsMobileComponent, {
              size: 'lg',
              windowClass: 'modal-right'
            });
            modalRef.componentInstance.events = events;
            modalRef.componentInstance.isDesktopView = true;
            //we trigger if the user delete an event from event card list
            modalRef.componentInstance.deleteEventSignal.subscribe((event: EventInput) => {
              this.deleteEvent(event);
            });
        }
      }
    });
  }

  /*
    Function to update the events of the agenda
    @param events : events to update
   */
  handleEvents(events: EventApi[]) {
    this.events = events;
    this.changeDetector.detectChanges(); // workaround for pressionChangedAfterItHasBeenCheckedError
  }

  /*
    Function to handle the click on an event
    @param clickInfo : information about the click (event clicked)
   */
  handleEventClick(clickInfo: EventClickArg) {
    if (window.innerWidth > 992) {
      const eventToSendToModal = clickInfo.event;
      const eventElement = clickInfo.el;
      const rect = eventElement.getBoundingClientRect();

      const modalPosition = {
        top: rect.top + window.scrollY + rect.height,
        left: rect.left + window.scrollX,
      };

      //c'est un event précis de sélectionné, ce n'est pas un jour
      this.agendaService.setCurrentEventListFromDayClicked(null);

      this.openEventDetails(modalPosition, eventToSendToModal);
    }
  }

  /*
    Function to open the event details modal
    @param position : final modal position
   */
  openEventDetails(position: { top: number; left: number }, eventToSendToModal: EventInput) {
    const modalRef: NgbModalRef = this.modalService.open(EventDetailsModalComponent, {
      backdrop: false,
      windowClass: 'custom-modal-position',
    });

    modalRef.componentInstance.event = eventToSendToModal; // Passe l'événement au modal
    modalRef.componentInstance.position = this.adjustModalPosition(position);

    const modalComponentInstance = modalRef.componentInstance as EventDetailsModalComponent;

    // Écoutez les évènements de la modal
    //modalComponentInstance.editEventSignal.subscribe(() => { this.editEvent(this.selectedEvent); });
    modalComponentInstance.deleteEventSignal.subscribe((event: EventInput) => { this.deleteEvent(event); })
  }

  /*
    Function to adjust the position of the modal
    @param position : final modal position to adjust
   */
  private adjustModalPosition(position: { top: number; left: number }): { top: number; left: number } {
    const windowWidth = window.innerWidth;
    const windowHeight = window.innerHeight;
    const modalWidth = 400; // Largeur estimée de la modale
    const modalHeight = 300; // Hauteur estimée de la modale

    // Adjust if overflows to the right or bottom
    let newLeft = position.left + modalWidth > windowWidth ? windowWidth - modalWidth - 20 : position.left;
    let newTop = position.top + modalHeight > windowHeight ? windowHeight - modalHeight - 20 : position.top;

    // Adjust if overflows to the left or top
    newLeft = newLeft < 0 ? 20 : newLeft;
    newTop = newTop < 0 ? 20 : newTop;

    return { top: newTop, left: newLeft };
  }

  generateFCRruleFromString(event: AgendaEventDto) {
    const rruleToReturn = RRule.fromString(event.eventRepeatRules);
    rruleToReturn.options.dtstart = new Date(
      event.eventStartDate.year,
      event.eventStartDate.month - 1,
      event.eventStartDate.day,
      event.eventStartDate.hour,
      event.eventStartDate.minute
    );
    // Vérifiez que les options supplémentaires sont cohérentes
    rruleToReturn.options.byhour = [event.eventStartDate.hour];
    rruleToReturn.options.byminute = [event.eventStartDate.minute];
    rruleToReturn.options.bysecond = [0];
    return rruleToReturn;
  }

  getDateFromEvent(dateDto: DateDto) {
    return new Date(
      dateDto.year,
      dateDto.month - 1,
      dateDto.day,
      dateDto.hour,
      dateDto.minute)
  }

  computeDuration(event: AgendaEventDto) {
    const startInMinutes = event.eventStartDate.hour * 60 + event.eventStartDate.minute;
    const endInMinutes = event.eventEndDate.hour * 60 + event.eventEndDate.minute;
    const totalMinutes = endInMinutes - startInMinutes;

    if (totalMinutes < 0) { return null; }

    const hours = Math.floor(totalMinutes / 60);
    const minutes = totalMinutes % 60;

    return `${hours}:${minutes.toString().padStart(2, '0')}`;
  }

  getExtendsProps(event: AgendaEventDto) {
    return {
      description: event.eventDescription,
      attendees: event.eventAttendees,
      location: event.eventLocation,
      categories: event.eventCategories,
      showableRRule: event.eventRepeatRuleShowable !== null ? event.eventRepeatRuleShowable : "Aucune récurrence",
      dtstart: this.getDateFromEvent(event.eventStartDate)
    };
  }

  updateEvents(dateInfo: DatesSetArg) {
    this.currDateInfo = dateInfo;
    if (this.currentAgenda === undefined) {
      return;
    }
    const { start, end } = dateInfo;

    const startDate = start.getTime()
    const endDate = end.getTime();


    this.agendaService.getEvents(
      this.currentAgenda.uri,
      startDate,
      endDate
    ).subscribe((data: AgendaEventDto[]) => {
      const updatedEvents: EventInput[] = data.map((event: AgendaEventDto) => {
        let rruleToAdd: RRule = null;
        if (event.eventRepeatRules !== null) {
          rruleToAdd = this.generateFCRruleFromString(event);
        }
        //Month date -1 -> index start to 0->11
        const eventInput: EventInput = {
          id: event.eventUID,
          title: event.eventName,
          start: this.getDateFromEvent(event.eventStartDate),
          end: this.getDateFromEvent(event.eventEndDate),
          allDay: event.eventAllDay,
          duration: rruleToAdd != null ? this.computeDuration(event) : null,
          rrule: rruleToAdd ? this.adaptRRuleForFullCalendar(rruleToAdd) : null,
          extendedProps: this.getExtendsProps(event), uid: event.eventUID
        };
        if (event.eventUrl) {
          eventInput.url = event.eventUrl;
        }
        return eventInput;
      });

      this.events = updatedEvents; // Met à jour le signal
      this.agendaMobileService.setEvents(updatedEvents);
      //une liste est déjà présente, on l'update
      if(this.agendaService.getCurrentEventListFromDayClicked() != null && this.agendaService.getCurrentEventListFromDayClicked().length > 0){
        const newEventList = this.agendaService.getEventsForDay(updatedEvents, this.agendaService.getCurrentDateClicked());
        this.agendaService.setCurrentEventListFromDayClicked(newEventList);
      }
      this.calendarOptions.events = updatedEvents; // Met à jour les options du calendrier
      this.changeDetector.detectChanges(); // workaround for pressionChangedAfterItHasBeenCheckedError
      for (const event of this.events) {
        this.customizeEventDisplay(event.id, event.extendedProps.categories[0]);
      }
      //the order is important, we need to customize the calendar after the events are loaded (to get background color and other classes)
      this.customizeCalendar();
      this.agendaMobileService.updateView();
    });
  }

  adaptRRuleForFullCalendar(rrule: RRule): any {
    return {
      freq: rrule.options.freq,
      interval: rrule.options.interval,
      byweekday: rrule.options.byweekday,
      dtstart: rrule.options.dtstart.toISOString(),
      until: rrule.options.until?.toISOString(),
    }
  }

  /*
    Function to get the color of the event according to the category
    @param categorie : category of the event (only one category is supported)
   */
  getEventColor(categorie: string): string {
    const convertedCategories = categorie !== undefined ? categorie : null;
    if (convertedCategories === null) return "ase-event-OTHER";
    else {return "ase-event-" + convertedCategories;}
  }

  private customizeEventDisplay(id: string, categorie: string) {
    const event = document.getElementById(id);
    event.classList.add(this.getEventColor(categorie));

    const eventTitle = event?.querySelector('.fc-event-title');
    const eventTime = event?.querySelector('.fc-event-time');
    const eventDot = event?.querySelector('.fc-daygrid-event-dot');
    eventDot?.remove();
    //Invert the title and the time, according to the figma design
    if (eventTitle && eventTime) {
      eventTime.parentElement?.insertBefore(eventTitle, eventTime);
    }

    //THIS FORMAT INDICATE AN ALLDAY EVENT -> NO HOURS
    if (event.querySelector("div > div > div > div") != null) {
      eventTime != null ? eventTime.classList.add(this.getEventColor(categorie)) : "";
    }
    event.classList.add(this.getEventColor(categorie));
  }

  /*
  Function to customize the general display of the calendar
   */
  private customizeCalendar() {
    const dayLineElements = document.querySelectorAll('.fc-col-header-cell');
    dayLineElements.forEach((dayLine: HTMLElement) => {
      dayLine.querySelector('a').classList.add('ase-day-line');
    });

    const todayElement = document.querySelector('.fc-day-today');
    if (todayElement != null) {
      todayElement.classList.add('ase-today');
      const todayNumber = todayElement.querySelector('.fc-daygrid-day-number');
      if (todayNumber != null) {
        todayNumber.classList.add('ase-today-number');
      }
    }

    const calendarDays = document.querySelector('.fc-scrollgrid');
    calendarDays.classList.add('ase-calendar-days');

    //customize add event btn
    const addEventBtn = document.querySelector('.fc-addEvent-button');
    addEventBtn.classList.add('btn');
    addEventBtn.classList.add('btn-primary');
  }

  /*
    Function to check if an element has a class that match the pattern
    @param element : element to check
    @param pattern : REGEX pattern to match
   */
  private hasClassPattern(element: Element, pattern: RegExp): boolean {
    if (!element || !pattern) {
      console.error("L'élément et le pattern sont requis.");
      return false;
    }
    // Récupérer la liste des classes de l'élément
    const classList = Array.from(element.classList);

    // Vérifier si une des classes correspond au pattern
    return classList.some(className => pattern.test(className));
  }

  editEvent(eventToEdit: EventApi) {
    const modalRef = this.modalService.open(EventEditionModalComponent, {
      backdrop: false,
      windowClass: 'custom-modal-position',
    });
    modalRef.componentInstance.event = this.eventApiToAgendaDto(eventToEdit);
    modalRef.componentInstance.editionType = POPUP_EDITION_TYPE.EDIT;

    // Écoutez l'événement `eventAdded`
    const modalComponentInstance = modalRef.componentInstance as EventEditionModalComponent;

    // Écoutez l'événement `eventAdded`
    modalComponentInstance.reloadSignal.subscribe(() => {
      this.updateEvents(this.currDateInfo);
    });
  }

  eventApiToAgendaDto(inputDate: EventApi) {
    const eventDto: AgendaEventDto = {
      eventName: inputDate.title, // Le titre correspond au nom de l'événement
      eventDescription: inputDate?.extendedProps?.description,
      eventLocation: inputDate?.extendedProps?.location,
      eventCategories: inputDate?.extendedProps?.categories[0],
      eventAttendees: inputDate?.extendedProps?.attendees,
      eventAllDay: inputDate?.allDay,
      eventUrl: "",
      eventStartDate: this.convertDateToDto(inputDate?.start),
      eventEndDate: this.convertDateToDto(inputDate?.end),
      eventRepeatRules: null,
      eventRepeatRuleShowable: inputDate?.extendedProps?.showableRRule,
      eventUID: inputDate?.extendedProps?.uid
    }
    return eventDto;
  }

  convertDateToDto(date: DateInput): DateDto {
    if (!date) {
      return null;
    }
    const dateObj = this.agendaService.normalizeDate(date);
    return {
      year: dateObj.getFullYear(),
      month: dateObj.getMonth() + 1, // Mois commence à 0 dans Date
      day: dateObj.getDate(),
      hour: dateObj.getHours(),
      minute: dateObj.getMinutes(),
    };
  }


  deleteEvent(event: EventInput) {
    const eventToDelete = event;

    const listMails: string[] = [];

    eventToDelete.extendedProps.attendees.forEach((attendee: { email: string }) => {
      if (attendee && attendee.email) {
        listMails.push(attendee.email);
      }
    });

    const eventInEventToSend: AgendaEventDto = {
        eventName: null,
        eventDescription: null,
        eventStartDate: this.convertDateToDto(eventToDelete.start),
        eventEndDate: this.convertDateToDto(eventToDelete.end),
        eventLocation: null,
        eventUrl: null,
        eventAttendees: null,
        eventAllDay: null,
        eventCategories: null,
        eventRepeatRules: null, // Pas de règles de répétition pour la suppression
        eventRepeatRuleShowable: null, // Pas de règles de répétition pour la suppression
        eventUID: null
    }

    const eventToSend: EditEventDto = {
      eventId: eventToDelete.id,
      eventName: eventToDelete.title,
      mails: listMails.join(','),
      description: eventToDelete.extendedProps.description,
      event: eventInEventToSend,
      childId: null,
    };

    this.agendaService.deleteEvent(eventToSend).subscribe((response: any) => {

      this.updateEvents(this.currDateInfo);
      //close modals
      this.modalService.dismissAll();
    });
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  mobileListCanBeShow() {
    return this.isMobileView && this.agendaService.getCurrentEventListFromDayClicked() != null && this.agendaService.getCurrentEventListFromDayClicked().length > 0;
  }
}
