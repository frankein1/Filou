// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {AgendaCategories} from "../../shared/models/all-agenda-dto";
import {EventInput} from "@fullcalendar/core";
import {TranslateService} from "@ngx-translate/core";
import {UtilsService} from "../../shared";
import {Injectable} from "@angular/core";

@Injectable({
    providedIn: 'root'
})
export class AgendaUtilsService{

    constructor(
        private translate: TranslateService
    ) {
    }
    getBadgeEvent(event: EventInput) {
        if (event?.extendedProps?.categories[0] === undefined){return 'badge-other';}
        const convertedCategories = event?.extendedProps?.categories[0];
        return 'badge-' + convertedCategories.toLowerCase();
    }

    getAgendaCategory(event: EventInput) {
        const categoryENUMLabel = event?.extendedProps?.categories[0];
        return this.translate.instant(`agenda.categories.${AgendaCategories[categoryENUMLabel]}`);
    }

    getDateLabel(event: EventInput) : string {
        let dateLabel = "";

        //si c'est un événement qui n'est pas sur une journée, il y a une date de debut et de fin (startDate / endDate)
        if(!event.allDay && event.end != null){
            let eventStartDate: Date;
            let eventEndDate: Date;

            // Vérifie le type et convertit si nécessaire
            if (typeof event.start === 'string') {
                eventStartDate = new Date(event.start);
            } else if (event.start instanceof Date) {
                eventStartDate = event.start;
            } else {
                throw new Error('Format de date invalide');
            }
            if (typeof event.end === 'string') {
                eventEndDate = new Date(event.end);
            } else if (event.end instanceof Date) {
                eventEndDate = event.end;
            } else {
                throw new Error('Format de date invalide');
            }

            if (!event.end || UtilsService.isDateSameDay(eventStartDate, eventEndDate)) {
                dateLabel += this.formatDate(eventStartDate);
                if (event.start) {
                    dateLabel = "De " + this.formatTime(eventStartDate);
                    if (event.end) {
                        dateLabel += " à " +  this.formatTime(eventEndDate);
                    }
                }
            }
            else {
                dateLabel += "Du " + this.formatDate(eventStartDate);
                dateLabel += " à " + this.formatTime(eventStartDate);
                dateLabel += " au " + this.formatDate(eventEndDate);
                if (!event.allDay) {
                    dateLabel += " à " + this.formatTime(eventEndDate);
                }
            }
        }
        //sinon, c'est un événement sur une journée, donc il n'y a qu'une date (date)
        else{
            let eventDate
            if (typeof event.start === 'string') {
                eventDate = new Date(event.start);
            } else if (event.start instanceof Date) {
                eventDate = event.start;
            } else {
                throw new Error('Format de date invalide');
            }
            dateLabel += this.formatDate(eventDate);

            if (event.end) {
                dateLabel += " à " + this.formatTime(eventDate);
                eventDate = event.end;
                dateLabel += " au " +  this.formatDate(eventDate) + " à " + this.formatTime(eventDate);
            }
        }

        return dateLabel;
    }

    formatDate(date : Date){
        return UtilsService.formatDate(date, 'DD/MM/YYYY');
    }

    formatTime(date : Date){
        return UtilsService.formatDate(date, 'HH[h]mm');
    }
}