// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { EventCategory } from 'src/app/profile/dto/event-category';
import { EventDetail } from 'src/app/profile/dto/events.interface';
import { EventService } from 'src/app/profile/service/event.service';
import { ProfileService } from 'src/app/profile/service/profile.service';
import { formatDate } from '@angular/common';
import { EventDto } from 'src/app/shared/models/event-dto';

@Component({
  selector: 'app-edit-event-modal',
  templateUrl: './edit-event-modal.component.html',
  styleUrl: './edit-event-modal.component.scss'
})
export class EditEventModalComponent {


  @Input() typeEvent: string;
  @Input() eventId: number;
  @Input() event: EventDetail;
  date = new Date();
  
  title: string
  eventForm: FormGroup;
  categoriesFiltered: EventCategory[];
  categories: EventCategory[];
  specificDate: Date;

  constructor(public activeModal: NgbActiveModal,
    private fb: FormBuilder,
    private eventService: EventService,
    private profileService: ProfileService
  ) { }

  ngOnInit(): void {    
    this.eventForm = this.fb.group({
      name: [this.event.eventName, [Validators.required, Validators.maxLength(50)]],
      url: [this.event.link, [Validators.maxLength(255)]],
      place: [this.event.place, [Validators.maxLength(255)]],
      startDate: [new Date(this.event.startDate), [Validators.required]],
      endDate: [this.event.endDate ? new Date(this.event.endDate) : null, []],
      comment: [this.event.comment, [Validators.maxLength(1000)]],
      categoryId: ['', Validators.required],
      mandatory: [this.event.required, [Validators.required]],
      eventType: ['', []],
    });

    this.eventService.getCategories().subscribe({
      next: (categories) => {
        this.categories = categories;
        this.filterCategories();
        this.setCategoryId();
      }
    });

    this.title = this.typeEvent === "Démarche" ? " la démarche" : " l'évènement"
    this.eventForm.patchValue({ mandatory: this.event.required ? 'true' : 'false' });
    this.eventForm.patchValue({ eventType: this.typeEvent === "Démarche" ? "Démarche" : "Evènement" });
  }

  get startDate() : Date {
    if (this.eventForm && this.eventForm.get('startDate').value) {
      return this.eventForm.get('startDate').value;
    }
    return null;
  }

  get endDate() : Date {
    if (this.eventForm && this.eventForm.get('endDate').value) {
      return this.eventForm.get('endDate').value;
    }
    return null;
  }

  setCategoryId(): void {
    const category = this.categoriesFiltered.find(cat => cat.label === this.event.category);
    if (category) {
      this.eventForm.patchValue({ categoryId: category.id });
    }
  }

  get isTypeProcedure() {
    return this.typeEvent === 'Démarche';
  }

  onDateRangeSelection(range: { startDate: Date, endDate: Date }) {
    if (range.startDate && range.endDate) {
      this.eventForm.get('startDate').setValue(range.startDate);
      this.eventForm.get('endDate').setValue(range.endDate);
    } else {
      this.eventForm.get('startDate').setValue(range.startDate);
      this.eventForm.get('endDate').setValue(null);
    }
  }

  filterCategories() {
    this.categoriesFiltered = this.categories?.filter(c => c.type === this.eventForm.value.eventType);
  }

  cancel() {
    this.activeModal.dismiss('cancel');
  }

  saveChanges() {

    if (this.isTypeProcedure) {
          this.eventForm.get('place')?.setValue(null);
        }
    if (this.eventForm.invalid) {
      this.eventForm.markAllAsTouched();
      return;
    }
    
        const formattedStartDate = formatDate(this.eventForm.value.startDate, 'yyyy-MM-dd', 'fr-FR');
        const formattedEndDate = this.eventForm.value.endDate !== null ? formatDate(this.eventForm.value.endDate, 'yyyy-MM-dd', 'fr-FR'):this.eventForm.value.endDate;
    
        const event: EventDto = {
          name: this.eventForm.value.name,
          comment: this.eventForm.value.comment,
          linkUrl: this.eventForm.value.url,
          place: this.eventForm.value.place,
          categoryId: Number(this.eventForm.value.categoryId),
          startDate: new Date (formattedStartDate),
          endDate: this.eventForm.value.endDate !== null ? new Date(formattedEndDate): this.eventForm.value.endDate,
          mandatory: (this.eventForm.value.mandatory == "true"),
          type: this.eventForm.value.eventType
        }

    if (this.typeEvent === 'Démarche') {
      this.profileService.updateProcedure(this.eventId, event).subscribe(() => {
        this.activeModal.close(event);
      }, error => {
        console.error('Error updating procedure', error);
        this.activeModal.dismiss();
      });
    } else if (this.typeEvent === 'Événement') {
      this.profileService.updateEvent(this.eventId,event).subscribe(() => {
        this.activeModal.close(event);
      }, error => {
        console.error('Error updating event', error);
        this.activeModal.dismiss();
      });
    }
  }
}
