// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input, Renderer2, ElementRef, OnInit, EventEmitter, Output} from '@angular/core';
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {EventApi, EventInput} from "@fullcalendar/core";
import { AuthentificationService, UtilsService } from 'src/app/shared';
import {TranslateService} from "@ngx-translate/core";
import {AgendaUtilsService} from "../../service/agendaUtilsService";
import {AgendaMobileService} from "../../service/agendaMobileService";
import {TagColor, TagSize} from "../../../shared/constants/tag.enum";
import {LinkLogo, LinkSize, LinkVariant} from "../../../shared/constants/link.enum";

@Component({
    selector: 'app-event-details-modal',
    templateUrl: './event-details-modal-component.html',
    styleUrls: ['./event-details-modal-component.scss']
})
export class EventDetailsModalComponent implements OnInit {
    @Input() event: EventInput;
    @Output() editEventSignal = new EventEmitter<void>;
    @Output() deleteEventSignal = new EventEmitter<EventInput>();
    isDeleteConfirmation: boolean;
    isMobileView: boolean;

    constructor(
        private renderer: Renderer2,
        private el: ElementRef,
        private modalService: NgbModal,
        private authentificationService: AuthentificationService,
        private agendaUtilsService: AgendaUtilsService,
        private agendaMobile: AgendaMobileService
    ) {}

    /*
        When called, this method will setup correctly the modal position
     */
    ngOnInit() {
        const windowHeight = window.innerHeight;
        const modal = this.el.nativeElement.querySelector('.modal-container');
        this.renderer.setStyle(modal, 'position', 'absolute');
        this.renderer.setStyle(modal, 'top', `${windowHeight * 0.4}px`);

        // check if modal is out of screen
        setTimeout(() => {
            const rect = modal.getBoundingClientRect();
            const windowWidth = window.innerWidth;
            const windowHeight = window.innerHeight;

            // Adjusts the position if the modal protrudes to the right or bottom
            if (rect.right > windowWidth) {
                this.renderer.setStyle(modal, 'left', `${windowWidth - rect.width - 20}px`); // Marge de 20px
            }
            if (rect.bottom > windowHeight) {
                this.renderer.setStyle(modal, 'top', `${windowHeight - rect.height - 20}px`); // Marge de 20px
            }

            // Adjusts if overhanging left or top
            if (rect.left < 0) {
                this.renderer.setStyle(modal, 'left', '20px'); // Marge de 20px
            }
            if (rect.top < 0) {
                this.renderer.setStyle(modal, 'top', '20px'); // Marge de 20px
            }
        });
        this.agendaMobile.isMobile.subscribe( (value) => {
            this.isMobileView = value;
        });
    }

    close() {
        this.modalService.dismissAll();
    }

    get dateLabel() : string {
        const event = this.event;
        return this.agendaUtilsService.getDateLabel(event);
    }

    formatDate(date : Date){
        return UtilsService.formatDate(date, 'DD/MM/YYYY');
    }

    formatTime(date : Date){
        return UtilsService.formatDate(date, 'HH[h]mm');
    }

    editEvent() {
        this.editEventSignal.emit();
    }

    toogleDeleteConfirmation(){
        this.isDeleteConfirmation = !this.isDeleteConfirmation;
    }

    deleteEvent() {
        this.deleteEventSignal.emit(this.event);
    }

    userHasPermission(permission: string): boolean {
        return this.authentificationService.userHasPermission(permission);
      }

    getAgendaCategory() {
        return this.agendaUtilsService.getAgendaCategory(this.event);
    }

    protected readonly TagSize = TagSize;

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

    protected readonly LinkLogo = LinkLogo;
    protected readonly LinkVariant = LinkVariant;
    protected readonly LinkSize = LinkSize;
}