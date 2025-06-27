// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { ProfileService } from '../../service/profile.service';
import { Router } from '@angular/router';
import {EventDetail, EventsByAge, ResponseModel} from '../../dto/events.interface';
import { Subscription } from 'rxjs';
import { ProfileData } from '../../dto/profile.interface';
import { NgbActiveModal, NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { LifePathModalComponent } from './popup/life-path-modal/life-path-modal.component';
import { AuthentificationService, UtilsService } from 'src/app/shared';
import { ModalDeleteConfirmation } from '../../../shared/modal/modal-delete/modal-delete-confirmation.component';
import { EditEventModalComponent } from './popup/edit-event-modal/edit-event-modal.component';
import { ToastService } from 'src/app/shared/services/toast.service';
import { EventRequestDto } from 'src/app/shared/models/event-dto';
import { ChildService } from 'src/app/child/service/child.service';

@Component({
  selector: 'app-parcour',
  templateUrl: './life-path.component.html',
  styleUrl: './life-path.component.scss'
})
export class LifePathComponent implements OnInit {

  profileData: ProfileData;
  eventRequest: EventRequestDto = {
      childId: null,
      typeEvent: '',
      startDate: null,
      endDate: null
  }

  event: EventDetail;
  events: ResponseModel;
  private lifePathSubscription: Subscription;

  constructor(private profileService: ProfileService, private router: Router, private ngbModal: NgbModal,
    private authentificationService: AuthentificationService,
    private childService: ChildService,
    public activeModal: NgbActiveModal,
    private utilsService: UtilsService,
    private toastService: ToastService
  ) { }

  ngOnInit() {
    this.profileService.getProfile().subscribe((profileData: ProfileData) => {
        this.profileData = profileData;
    });
    this.loadEvents()
  }


  loadEvents() {
    const childId = this.childService.getSelectedChidId();
    this.eventRequest.childId = childId;

    this.lifePathSubscription = this.profileService.getLifePath(this.eventRequest).subscribe((response: ResponseModel) => {
      this.events = response
    });

  }

  hasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  openModalEvent() {
    const activeModal = this.ngbModal.open(LifePathModalComponent, {
      backdrop: 'static',
      backdropClass: 'customBackdrop',
      size: 'xl',
    });
    activeModal.result.then(
      (response) => {
        this.event = response
        this.loadEvents();
      }
    );
  }

  ngOnDestroy() {

    if (this.lifePathSubscription) {
      this.lifePathSubscription.unsubscribe();
    }
  }

  cancel() {
    this.activeModal.dismiss('cancel');
  }

  openDeleteModal(eventId: number, typeEvent: string, nameEvent: string) {

    const modalRef = this.ngbModal.open(ModalDeleteConfirmation, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.typeEvent = typeEvent;
    modalRef.componentInstance.eventId = eventId;
    const eventType = typeEvent === "Démarche" ? " la démarche" : " l'évènement"
    modalRef.componentInstance.message = `Êtes-vous sûr de vouloir supprimer ${eventType} "${nameEvent}" ?`;
    modalRef.result.then(
      () => {
        this.utilsService.showSpinner();
        this.deleteEvent(typeEvent, eventId, nameEvent);
      }
    );

  }

  findEvent(eventId: string, typeEvent: string) {
    if (this.events) {
      // Check in eventsByAge
      for (const ageGroup of this.events.eventsByAge) {
        for (const event of ageGroup.details) {
          if (event?.eventId?.toString() === eventId && event?.typeEvent === typeEvent) {
            return event;
          }
        }
      }

      if (typeEvent === "Démarche") {
        // Check in proceduresToCome
        for (const procedure of this.events.proceduresToCome.details) {
          if (procedure?.eventId?.toString() === eventId && procedure?.typeEvent === typeEvent) {
            return procedure;
          }
        }
      }
    }
    return null;
  }

  openEditEventModal(event : EventDetail): void {
    this.event = this.findEvent(event.eventId.toString(), event.typeEvent)
    const modalRef = this.ngbModal.open(EditEventModalComponent, {
      size: 'lg',
      centered: true,
      backdrop: 'static',
      backdropClass: 'customBackdrop'
    });
    modalRef.componentInstance.typeEvent = event.typeEvent;
    modalRef.componentInstance.eventId = event.eventId;
    modalRef.componentInstance.event = this.event;

    modalRef.result.then(
      (result) => {
        this.loadEvents();
      },
      (reason) => {
      }
    );
  }

  deleteEvent(typeEvent: string, eventId: number, nameEvent: string) {
    if (typeEvent === 'Démarche') {
      this.profileService.deleteProcedure(eventId).subscribe(() => {
        this.toastService.show(`La démarche "${nameEvent}" a été supprimée.`, { classname: 'bg-success text-white', delay: 3000 });
        this.utilsService.hideSpinner();
        this.loadEvents();
      }, error => {
        this.toastService.show(`La démarche "${nameEvent}" n'a pas pu être supprimée.`, { classname: 'bg-warning text-white', delay: 3000 });
        this.utilsService.hideSpinner();
      });
    } else if (typeEvent === 'Événement') {
      this.profileService.deleteEvent(eventId).subscribe(() => {
        this.toastService.show(`L'évènement "${nameEvent}" a été supprimé.`, { classname: 'bg-success text-white', delay: 3000 });
        this.utilsService.hideSpinner();
        this.loadEvents();
      }, error => {
        this.toastService.show(`L'évènement "${nameEvent}" n'a pas pu être supprimé.`, { classname: 'bg-warning text-white', delay: 3000 });
        this.utilsService.hideSpinner();
      });
    }
  }

}
