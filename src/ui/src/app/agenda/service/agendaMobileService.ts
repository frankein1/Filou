// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable, OnDestroy} from "@angular/core";
import {EventInput} from "@fullcalendar/core";
import {BehaviorSubject} from "rxjs";
import {AgendaService} from "./agendaService";

@Injectable({
    providedIn: 'root'
})
export class AgendaMobileService implements OnDestroy{
    private minMobileWidth = 992;


    private events: EventInput[] = [];
    private isMobileSubject = new BehaviorSubject<boolean>(window.innerWidth < this.minMobileWidth);

    // Observable auquel les autres services peuvent s'abonner
    isMobile = this.isMobileSubject.asObservable();

    header_days = ["Lundi","Mardi","Mercredi","Jeudi","Vendredi","Samedi","Dimanche"];

    constructor(
        private agendaService: AgendaService
    ) {
        this.isMobile = this.isMobileSubject.asObservable();
        this.updateView();
    }

    ngOnDestroy() {
        this.removeListnerToDayGrids();
    }

    public setEvents(events: EventInput[]) {
        this.events = events;
    }

    /** Met à jour les éléments en mode mobile ou desktop */
    public updateView() {
        this.isMobileSubject.next(window.innerWidth < this.minMobileWidth);
        //c'est bien la vue mobile
        if (this.isMobileSubject.getValue()) {
            this.applyMobileFormatting();
            this.addListnerToDayGrids();
        }
        //on retablit la vue desktop
        else {
            this.removeMobileFormatting();
            this.removeListnerToDayGrids();
        }
    }

    addListnerToDayGrids(){
        const daygrids = document.querySelectorAll(".fc-daygrid-day"); // Sélectionne chaque cellule de jour
        daygrids.forEach(dayCell => {
            // Supprime les anciens écouteurs pour éviter les doublons
            dayCell.removeEventListener("click", this.handleMobileDayClick);
            dayCell.addEventListener("click", this.handleMobileDayClick);
        });
    }

    private handleMobileDayClick = (event: Event) => {
        const dayCell = event.currentTarget as HTMLElement;
        const dateStr = dayCell.getAttribute("data-date"); // FullCalendar met la date ici
        if (!dateStr) return;

        const clickedDate = new Date(dateStr);
        const events = this.agendaService.getEventsForDay(this.events, clickedDate);
        this.agendaService.setCurrentEventListFromDayClicked(events);
    };

    private handleDesktopEventList = (event: Event) => {
        const eventInfosContainer = event.currentTarget as HTMLElement;
        const dateStr = eventInfosContainer.getAttribute("data-date");

        if (!dateStr) return;

        const clickedDate = new Date(dateStr);

        const events = this.agendaService.getEventsForDay(this.events, clickedDate);
        this.agendaService.setCurrentEventListFromDayClicked(events);
    }

    removeListnerToDayGrids() {
        const daygrids = document.querySelectorAll(".fc-daygrid-day"); // Sélectionne chaque cellule de jour
        daygrids.forEach(dayCell => {
            // Supprime les anciens écouteurs pour éviter les doublons
            dayCell.removeEventListener("click", this.handleMobileDayClick);
        });
    }

    applyMobileFormatting() {
        //header changes
        this.switchToMobileHeader();
        //event changes
        this.switchToMobileEvent();
    }

    removeMobileFormatting() {
        this.switchToDesktopHeader();
        this.switchToDesktopEvent();
    }

    switchToMobileHeader(){
        const headers_days = document.getElementsByClassName("ase-day-line");
        for (let i = 0; i < headers_days.length; i++) {
            headers_days[i].innerHTML = headers_days[i].innerHTML.substring(0, 1);
        }
    }
    switchToDesktopHeader(){
        const headers_days = document.getElementsByClassName("ase-day-line");
        for (let i = 0; i < headers_days.length; i++) {
            headers_days[i].innerHTML = this.header_days[i];
        }
    }

    switchToMobileEvent(){
        const daygrids = document.querySelectorAll(".fc-daygrid-day-events");
        daygrids.forEach(dayCell => {
            //on remet tout comme avant
            //on retire la div event-mobile-container
            const eventMobileContainer = dayCell.querySelector(".event-mobile-container");
            if(eventMobileContainer){
                eventMobileContainer.remove();
            }

            const eventsContainer = dayCell.querySelectorAll(".fc-daygrid-event-harness");

            //on ré-affiche tous les événements
            eventsContainer.forEach(container =>{
                //override position and displa block
                this.applyEventStyles(container);
            });
            if(eventsContainer.length > 2){
                const eventInfosContainerExist = dayCell.querySelector(".event-infos-container");
                if(eventInfosContainerExist){
                    eventInfosContainerExist.remove();
                }
                //on masque les événements
                eventsContainer.forEach(container =>{
                    container.setAttribute("style", "display: none;");
                });

                //on génère une div (pour gérer tout le contenu dans une classe)
                const eventMobileContainer = document.createElement("div");
                eventMobileContainer.classList.add("event-mobile-container");

                //on génère un point
                const eventElement = eventsContainer[0].querySelector(".fc-event");
                const eventDot = this.generateEventDot(eventElement);
                eventMobileContainer.appendChild(eventDot);

                //on ajoute le nombre d'événements cachés
                const hiddenEvents = eventsContainer.length - 1;
                const hiddenEventsElement = document.createElement("span");
                hiddenEventsElement.className = "event-more-count";
                hiddenEventsElement.textContent = `+${hiddenEvents}`;
                eventMobileContainer.appendChild(hiddenEventsElement);

                dayCell.appendChild(eventMobileContainer);
            }
            else{
                //on masque les événements
                eventsContainer.forEach(container =>{
                    container.setAttribute("style", "display: none;");
                });
                //on génère une div (pour gérer tout le contenu dans une classe)
                const eventMobileContainer = document.createElement("div");
                eventMobileContainer.className = "event-mobile-container";
                eventsContainer.forEach((container, index) =>{
                    const eventElement = eventsContainer[index].querySelector(".fc-event");
                    const eventDot = this.generateEventDot(eventElement);
                    eventMobileContainer.appendChild(eventDot);
                });
                dayCell.appendChild(eventMobileContainer);
            }
        });
        const dayGridBottom = document.querySelectorAll('.fc-daygrid-day-bottom');
        dayGridBottom.forEach(dayGrid => {
            dayGrid.setAttribute("style", "margin-top: 0px;");
        });

        //edit style for first event
        const firstEvent = document.querySelector(".fc-h-event .fc-event-main");
        if(firstEvent){
            firstEvent.setAttribute("style", "color:");
        }
    }
    switchToDesktopEvent(){
        const daygrids = document.querySelectorAll(".fc-daygrid-day-events");
        daygrids.forEach(dayCell => {
            //on remet tout comme avant
            //on retire la div event-mobile-container
            const eventMobileContainer = dayCell.querySelector(".event-mobile-container");
            if(eventMobileContainer){
                eventMobileContainer.remove();
            }

            const eventsContainer = dayCell.querySelectorAll(".fc-daygrid-event-harness");
            //dans tous les cas, on retire le compteur (on va le re-calculer)
            const eventInfosContainerExist = dayCell.querySelector(".event-infos-container");
            if(eventInfosContainerExist){
                eventInfosContainerExist.remove();
            }
            //on ré-affiche tous les événements
            if(eventsContainer.length > 3){
                //on re-affihe uniquement les trois premiers
                for(let i=0; i<3; i++){
                    eventsContainer[i].setAttribute("style", "display: block;");
                }
                for(let i=3; i<eventsContainer.length; i++){
                    eventsContainer[i].setAttribute("style", "display: none;");
                }
                if(dayCell.querySelector("#event-infos-container")){
                    dayCell.querySelector("#event-infos-container").remove();
                }
                //on ajoute le nombre d'événements cachés
                const eventInfosContainer = document.createElement("div");
                eventInfosContainer.classList.add("event-infos-container");

                const hiddenEvents = eventsContainer.length - 3;
                if(hiddenEvents > 0){
                    const hiddenEventsElement = document.createElement("span");
                    hiddenEventsElement.className = "event-more-count";
                    hiddenEventsElement.textContent = `+${hiddenEvents}`;
                    eventInfosContainer.appendChild(hiddenEventsElement);
                }
                const objWithDateDate = dayCell.closest('td');
                //on recupère la date du jour cliqué
                eventInfosContainer.setAttribute("data-date", objWithDateDate.getAttribute("data-date"));
                eventInfosContainer.addEventListener("click", this.handleDesktopEventList);
                dayCell.appendChild(eventInfosContainer);
            }
            else{
                eventsContainer.forEach(container =>{
                    this.applyEventStyles(container);
                    container.setAttribute("style", "display: block;");
                    container.classList.remove("fc-daygrid-event-harness-abs");
                });
            }
        });
        //edit style for first event
        const firstEvent = document.querySelector(".fc-h-event .fc-event-main");
        if(firstEvent){
            firstEvent.setAttribute("style", "color:");
        }
    }

    applyEventStyles(eventContainer: Element) {
        eventContainer.setAttribute("style", "position: relative; display: block;");
        eventContainer.classList.remove("fc-daygrid-event-harness-abs");

        //remove overflow on time
        const timeElement = eventContainer.querySelector(".fc-event-time");
        if (timeElement) {
            timeElement.setAttribute("style", "overflow: visible !important;");
        }
    }

    generateEventDot(eventElement: Element): HTMLElement {
        const eventDot = document.createElement("span");
        eventElement.classList.forEach(className => {
            if (className.startsWith("ase-event-")) {
                const split = className.split("-");
                eventDot.classList.add("ase-event-dot-"+split[2]);
                return;
            }
        });
        eventDot.classList.add("event-dot");
        return eventDot;
    }

}