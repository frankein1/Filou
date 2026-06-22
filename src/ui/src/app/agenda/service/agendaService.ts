// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {HttpClient, HttpParams} from "@angular/common/http";
import {EnvService} from "../../shared/services/env.service";
import {DateInput, EventInput} from "@fullcalendar/core";
import {BehaviorSubject, Observable} from "rxjs";
import {AttendeeDto, EditEventDto} from "../../shared/models/all-agenda-dto";

@Injectable({
    providedIn: 'root'
})
export class AgendaService {
    baseUrl: string;
    urlGetEvents: string;

    private currentEventOnSelectedDateSubject = new BehaviorSubject<EventInput[]>([]);
    currentEventsOnSelectedDate = this.currentEventOnSelectedDateSubject.asObservable();
    currentDateClicked: Date = new Date();

    constructor(private http: HttpClient, private env: EnvService) {
        this.baseUrl = this.env.apiUrl + '/agenda';
        this.urlGetEvents = this.baseUrl + '/all?agendaName=';
    }

    getEvents(agendaName: string, startDate?: number, endDate?: number) {
        let params = new HttpParams().set('agendaName', agendaName);

        if (startDate) {
            params = params.set('startdate', startDate);
        }
        if (endDate) {
            params = params.set('enddate', endDate);
        }

        // Utiliser les paramètres dans la requête GET
        return this.http.get(this.baseUrl + '/all', { params });
    }

    getEventsForDay(eventList: EventInput[], date: Date): EventInput[] {
        return eventList.filter(event => {
            const eventDate = this.normalizeDate(event.start);
            return eventDate.toDateString() === date.toDateString();
        });
    }
    formatDateWithoutSeparatorToDateWithSeparator(dateString: string): string {
        // Vérifier si la date est au bon format YYYYMMDD
        if (!/^\d{8}$/.test(dateString)) {
            throw new Error("Le format de la date doit être YYYYMMDD.");
        }

        // Extraire l'année, le mois et le jour de la chaîne
        const year = dateString.substring(0, 4);
        const month = dateString.substring(4, 6);
        const day = dateString.substring(6, 8);

        // Construire la chaîne avec l'heure fixée à minuit UTC
        return `${year}-${month}-${day}`;
    }
    getAgendasName() {
        return this.http.get(this.baseUrl + '/allagendas');
    }

    addEvent(event: EditEventDto) {
        return this.http.post<EditEventDto>(this.baseUrl + "/add",event);
    }

    searchAttendees(): Observable<AttendeeDto[]> {
        return this.http.get<AttendeeDto[]>(this.baseUrl + '/searchAttendees');
    }

    toLocalIsoString(date: any): string {
        /**
         * Convertit un objet Date ou une chaîne ISO en une chaîne ISO en conservant l'heure locale.
         * @param date - L'objet Date ou une chaîne ISO à convertir.
         * @returns La chaîne ISO en heure locale.
         */

        // Si la date est une chaîne, la convertir en objet Date
        if (typeof date === 'string') {
            date = new Date(date);
        }

        // Vérifier que la conversion a réussi
        if (!(date instanceof Date) || isNaN(date.getTime())) {
            throw new Error('Invalid date');
        }

        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0'); // Les mois commencent à 0
        const day = String(date.getDate()).padStart(2, '0');
        const hour = String(date.getHours()).padStart(2, '0');
        const minute = String(date.getMinutes()).padStart(2, '0');

        return `${year}-${month}-${day}T${hour}:${minute}`;
    }

    deleteEvent(event: EditEventDto) {
        return this.http.delete<EditEventDto>(this.baseUrl + "/deleteEvent", { body: event })
    }

    private formatDatePart(value: number): string {
        return value.toString().padStart(2, '0');
    }

    private formatTime(hour: number, minute: number): string {
        return `${this.formatDatePart(hour)}:${this.formatDatePart(minute)}`;
    }

    normalizeDate(dateInput: DateInput): Date {
        if (dateInput instanceof Date) {
            return dateInput;
        } else if (typeof dateInput === 'string' || typeof dateInput === 'number') {
            return new Date(dateInput);
        } else if (Array.isArray(dateInput)) {
            // Si c'est un tableau [year, month, day], il faut bien gérer le mois (car en JS, janvier = 0)
            return new Date(dateInput[0], dateInput[1] - 1, dateInput[2]);
        } else {
            throw new Error("Format de date invalide");
        }
    }

    setCurrentEventListFromDayClicked(clickedDate: EventInput[]) {
        this.currentEventOnSelectedDateSubject.next(clickedDate);
    }

    getCurrentEventListFromDayClicked(): EventInput[] {
        return this.currentEventOnSelectedDateSubject.getValue();
    }

    getCurrentDateClicked(): Date {
        return this.currentDateClicked;
    }
}
