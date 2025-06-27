// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {
    Component,
    ElementRef,
    EventEmitter,
    Input,
    OnChanges,
    OnInit,
    Output,
    Renderer2,
    SimpleChanges,
    ViewChild
} from '@angular/core';
import { NgbDateStruct, NgbModal, NgbTimeStruct } from "@ng-bootstrap/ng-bootstrap";
import { FormBuilder, FormGroup, Validators } from "@angular/forms";
import {
    AgendaCategories,
    AgendaEventDto,
    AttendeeDto,
    DateDto, EditEventDto
} from "../../../../shared/models/all-agenda-dto";
import { AgendaService } from "../../../service/agendaService";
import { POPUP_EDITION_TYPE } from "../../../../shared/constants/popup_type";
import { UtilsService } from 'src/app/shared';
import { DatePickerComponent } from 'src/app/shared/component/date-picker/date-picker.component';
import { DateRange } from 'src/app/shared/models/date-range-dto';
import { DatePickerRangeComponent } from 'src/app/shared/component/date-picker-range/date-picker-range.component';
import { TranslateService } from "@ngx-translate/core";

@Component({
    selector: 'app-new-event-modal',
    templateUrl: './event-edition-modal-component.html',
    styleUrls: ['./event-edition-modal-component.scss']
})
export class EventEditionModalComponent implements OnInit, OnChanges {
    @Input() editionType: POPUP_EDITION_TYPE;
    @Input() nextcloudChildId: string;
    @Input() event: AgendaEventDto;
    @Output() reloadSignal = new EventEmitter<boolean>();
    @ViewChild("datePickerStartDate") datePickerStartDate: DatePickerComponent;
    @ViewChild("datePickerEndDate") datePickerEndDate: DatePickerComponent;
    @ViewChild("datePickerRangeDate") datePickerRangeDate: DatePickerRangeComponent;

    form: FormGroup;
    START_DATE = 'start';
    END_DATE = 'end';
    errorMessage: string;
    selectedCategorie: string = '';
    formSubmitted = false;
    attendeeList: { email: string; showableName: string }[] = [];
    attendeeSelected: { email: string; showableName: string }[] = [];
    defaultTimeStart: NgbTimeStruct = { hour: 14, minute: 0, second: 0 }
    defaultTimeEnd: NgbTimeStruct = { hour: 15, minute: 0, second: 0 }

    isCategorieOpen: boolean = false;

    categories: { key: string, label: string }[];
    constructor(private renderer: Renderer2,
        private el: ElementRef,
        private modalService: NgbModal,
        private agendaService: AgendaService,
        private fb: FormBuilder,
        private translate: TranslateService
    ) {
        this.initEventForm();
        this.categories = this.getTranslatedCategories();
    }

    getTranslatedCategories(): { key: AgendaCategories; label: string }[] {
        return Object.values(AgendaCategories).map(category => ({
            key: category,
            label: this.translate.instant(`agenda.categories.${category}`)
        }));
    }

    initEventForm() {
        this.form = this.fb.group({
            eventName: [null, [Validators.required, Validators.maxLength(50)]],
            eventDescription: [''],
            eventStartDate: [null, [Validators.required]],
            eventStartTime: [this.defaultTimeStart, [Validators.required]],
            eventEndDate: [null, [Validators.required]],
            eventEndTime: [this.defaultTimeEnd],
            eventLocation: [''],
            eventAllDay: [false, [Validators.required]],
            eventCategorie: ['', [Validators.required]],
            eventRepeatRules: [''],
            eventAttendees: [''],
            eventUrl: ['']
        });

        this.form.markAllAsTouched();
    }

    /*
        When called, this method will setup correctly the modal position
     */
    ngOnInit() {
        this.event.eventAllDay = false;
        // Apply position to modal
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

        this.searchingAttendees();
        this.form.markAllAsTouched();

        // if(this.event != undefined){
        //     this.form.patchValue({
        //         eventName: this.event.eventName,
        //         eventDescription: this.event.eventDescription,
        //         eventLocation: this.event.eventLocation,
        //         eventUrl: null,
        //     });
        // }
    }

    ngOnChanges(changes: SimpleChanges) {
        if (changes.event) {
            this.event = changes.event.currentValue;
        }
    }

    close() {
        this.modalService.dismissAll();
    }

    allDayChanged(isAllDay: boolean) {
        this.form.controls['eventEndDate'].setValidators(isAllDay ? null : [Validators.required]);
        if (isAllDay) {
            this.datePickerRangeDate.startDate = this.startDate;
            if (this.endDate
                && !UtilsService.isDateEquals(this.endDate, this.startDate)) {
                this.datePickerRangeDate.endDate = this.endDate;
            } else {
                this.datePickerRangeDate.endDate = null;
            }
        } else {
            this.datePickerStartDate.onDateSelection(UtilsService.dateToNgbDateStruct(this.startDate));
            if (this.endDate) {
                this.datePickerEndDate.onDateSelection(UtilsService.dateToNgbDateStruct(this.endDate));
            } else {
                this.datePickerEndDate.onDateSelection(UtilsService.dateToNgbDateStruct(this.startDate));
            }
        }
    }

    startDateChanged(date: NgbDateStruct) {
        this.form.get('eventStartDate').setValue(UtilsService.toDate(date));
        if (!this.endDate) {
            this.datePickerEndDate.onDateSelection(date);
        }
        if (UtilsService.toDate(date) > this.endDate) {
            this.datePickerEndDate.onDateSelection(date);
        }
    }

    startTimeChanged(time: NgbTimeStruct) {
        this.form.get('eventStartTime').setValue(time);

    }
    endDateChanged(date: NgbDateStruct) {
        if (UtilsService.toDate(date) < this.startDate) {
            this.datePickerEndDate.onDateSelection(UtilsService.dateToNgbDateStruct(this.startDate));
            this.form.get('eventEndDate').setValue(this.startDate);
        } else {
            this.form.get('eventEndDate').setValue(UtilsService.toDate(date));
        }
    }

    endTimeChanged(time: NgbTimeStruct) {
        this.form.get('eventEndTime').setValue(time);
    }

    get endDate(): Date {
        return this.form.get('eventEndDate').value;
    }

    get startDate(): Date {
        return this.form.get('eventStartDate').value;
    }

    onDateRangeSelection(range: DateRange) {
        if (range.startDate && range.endDate) {
            this.form.get('eventStartDate').setValue(range.startDate);
            this.form.get('eventEndDate').setValue(range.endDate);
        } else {
            this.form.get('eventStartDate').setValue(range.startDate);
            this.form.get('eventEndDate').setValue(null);
        }
    }

    saveEvent() {
        this.formSubmitted = true;
        this.errorMessage = null;
        if (this.form.invalid) {
            return;
        }
        this.event.eventName = this.form.get('eventName').value;
        const eventAllDay = this.form.get('eventAllDay').value;
        this.event.eventAllDay = eventAllDay;

        const startDate: Date = this.form.get('eventStartDate').value;
        let endDate: Date = this.form.get('eventEndDate').value;
        if (!endDate) {
            endDate = startDate;
        }
        if (!eventAllDay) {
            const startTime: NgbTimeStruct = this.form.get('eventStartTime').value;
            startDate.setHours(startTime.hour);
            startDate.setMinutes(startTime.minute);

            const endTime: NgbTimeStruct = this.form.get('eventEndTime').value;
            endDate.setHours(endTime.hour);
            endDate.setMinutes(endTime.minute);
        }

        if (UtilsService.isDateAfter(startDate, endDate)) {
            this.errorMessage = "La date de début doit être avant la date de fin.";
            return;
        }

        this.event.eventStartDate = DateDto.fromDate(startDate);
        this.event.eventEndDate = DateDto.fromDate(endDate);

        this.setCategorie(this.form.get('eventCategorie').value);

        if (this.form.get('eventDescription').value) {
            this.event.eventDescription = this.form.get('eventDescription').value;
        }

        if (this.form.get('eventLocation').value) {
            this.event.eventLocation = this.form.get('eventLocation').value;
        }

        if (this.form.get('eventRepeatRules').value) {
            this.event.eventRepeatRules = this.form.get('eventRepeatRules').value;
        }

        if (this.form.get('eventUrl').value) {
            this.event.eventUrl = this.form.get('eventUrl').value;
        }

        if (this.attendeeSelected.length > 0) {
            this.event.eventAttendees = this.attendeeSelected.map(attendee => new AttendeeDto(attendee.email, attendee.showableName));
        }

        const eventToSend: EditEventDto = {
            event: this.event,
            childId: this.nextcloudChildId,
            description: this.event.eventDescription,
            eventName: null,
            eventId: null,
            mails: null
        };

        this.agendaService.addEvent(eventToSend).subscribe(() => {
            this.reloadSignal.emit(true);
            this.close();
        });

    }

    setCategorie(categorie) {
        this.event.eventCategories = [];
        this.event.eventCategories.push(categorie);
    }

    onCategorieChange(categorie: string) {
        this.selectedCategorie = categorie;
    }

    valueSearched = undefined;
    searchingAttendees() {
        this.agendaService.searchAttendees().subscribe((response: string[]) => {
            this.attendeeList = [];
            response.forEach((item) => {
                const split = item.split('/');
                //if the email is not already in the list, we can consider the contact isn't already added
                const elementToAdd = { email: split[0], showableName: split[1] };
                let alreadyAdded = false;
                for (let i = 0; i < this.attendeeSelected.length; i++) {
                    if (this.attendeeSelected[i].email === elementToAdd.email) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (!alreadyAdded) { this.attendeeList.push(elementToAdd); }
            });
        });
    }

    isAllDayEvent() {
        return this.form.get('eventAllDay').value;
    }

    // will return all curr selected attendees, only the last one will be checked and added
    computeAttendee(selectedPosition: { email: string; showableName: string }[]) {
        // we've removed an attendee
        if (selectedPosition.length < this.attendeeSelected.length) {
            let currAttendee = undefined;
            for (let i = 0; i < this.attendeeSelected.length; i++) {
                currAttendee = this.attendeeSelected[i];
                for (let j = 0; j < selectedPosition.length; j++) {
                    if (selectedPosition[j].email == this.attendeeSelected[i].email) {
                        currAttendee = undefined;
                        break;
                    }
                }
                //we found the attendee removed, we put it in the attendeeList
                if (currAttendee != undefined) {
                    this.attendeeSelected = [...selectedPosition];
                    this.attendeeList = [...this.attendeeList, currAttendee];
                    this.attendeeList = [...this.attendeeList];
                    return;
                }
            }
        }
        //we added an attendee
        else {
            //foreach element selected
            for (let i = 0; i < selectedPosition.length; i++) {
                for (let j = 0; j < this.attendeeList.length; j++) {
                    //we remove it in the selectionList (attendeeList)
                    if (selectedPosition[i].email == this.attendeeList[j].email) {
                        const indexToRemove = this.attendeeList.indexOf(this.attendeeList[j]);
                        this.attendeeSelected = [...this.attendeeSelected, this.attendeeList[j]];
                        this.attendeeList.splice(indexToRemove, 1);
                    }
                }
            }
            this.attendeeList = [...this.attendeeList];
            return;
        }
    }

    protected readonly Array = Array;

    protected readonly POPUP_EDITION_TYPE = POPUP_EDITION_TYPE;

    get attendeeListClass(): string {
        const count = this.attendeeList?.length || 0;
        if (count === 1) return 'one-item';
        if (count === 2) return 'two-items';
        if (count === 3) return 'three-items';
        return 'more-items';
    }

    checkSelection(event: Event, selectElement: HTMLSelectElement) {
        this.isCategorieOpen = false;

        // Retire le focus après la sélection
        setTimeout(() => {
            selectElement.blur();
        }, 100); // Petit délai pour s'assurer que la sélection est bien prise en compte
    }
}