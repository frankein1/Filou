// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, Input, ViewChild } from '@angular/core';
import { FormGroup, FormBuilder, Validators, FormArray } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { AutonomyDto, Child, thematicList } from '../../dto/AutonomyDto';
import { UtilsService } from 'src/app/shared';
import { AutonomyService } from '../../service/autonomie.service';
import { InvitationDto } from '../../dto/InvitationDto';
import { ToastService } from 'src/app/shared/services/toast.service';
import { ChildService } from 'src/app/child/service/child.service';
import { NotificationService } from 'src/app/notification/service/notification.service';

@Component({
  selector: 'app-invitation-form',
  templateUrl: './invitation-form.component.html',
  styleUrl: './invitation-form.component.scss'
})
export class InvitationFormComponent {

  invitationForm: FormGroup;
  @Input() autonomyData: AutonomyDto;
  @Input() proId: number;
  @ViewChild('inputRef', { static: false }) inputElement!: ElementRef;

  isSaveButtonDisabled: boolean = true;
  isEmptySearch: boolean = false;

  purposeOptions = [
    { id: 1, name: 'Entretien des 16 ans' },
    { id: 2, name: 'Entretien des 17 ans' },
    { id: 3, name: 'Passage à la majorité' }
  ];

  filteredChildren: Child[] = [];
  selectedChildren: Child[] = [];
  selectedThematic: thematicList[] = [];

  allChecked: boolean = false;
  isShowDropdown: boolean = false;

  constructor(public activeModal: NgbActiveModal,
    private fb: FormBuilder,
    private utilsService: UtilsService,
    private toastService: ToastService,
    private autonomyService: AutonomyService,
    private childService: ChildService,
    private notificationService: NotificationService
  ) {
    this.invitationForm = this.fb.group({
      purpose: [''],
      thematicList: [this.fb.array([], [Validators.required])],
      childrenSelected: []
    });

    this.invitationForm.markAllAsTouched();
  }

  get thematicList(): FormArray {
    return this.invitationForm.get('thematicList') as FormArray;
  }

  onCheckboxChange(event: any) {
    const thematicId = event.target.value;
    const thematicName = event.target.name;
    const isChecked = event.target.checked;

    if (isChecked) {
      let thematic: thematicList = {
        thematic: thematicName,
        thematicId: thematicId,
        checked: true
      }

      this.selectedThematic.push(thematic);
    } else {
      const index = this.selectedThematic.findIndex(x => x.thematicId === thematicId);
      if (index !== -1) {
        this.selectedThematic.splice(index, 1);
      }
    }

    this.updateThematicCheckedStatus(thematicId, isChecked);
    this.checkIfAllowToSendForm();
  }

  onClickThematic(thematic: thematicList) {
    const checkbox = document.querySelector(`input[value="${thematic.thematicId}"]`) as HTMLInputElement;
    if (checkbox) {
      this.onCheckboxChange({ target: checkbox });
    }
    this.checkIfAllowToSendForm();
    thematic.checked = !thematic.checked;
    this.allChecked = this.autonomyData.thematicList.every(thematic => thematic.checked);
  }

  checkIfAllowToSendForm(): void {
    this.isSaveButtonDisabled = !(this.selectedThematic.length > 0 && this.selectedChildren.length > 0);
  }

  onChildSelected(value: string): void {
    if (value !== '') {
      this.isEmptySearch = false;
      this.filteredChildren = this.autonomyData.children.filter(child =>
        (child.childName.split(' ')[0].toLowerCase().includes(value.toLowerCase())
          || child.childName.split(' ')[1].toLowerCase().includes(value.toLowerCase())) &&
        !this.selectedChildren.some(selectedChild => selectedChild.childName === child.childName)
      );
    } else {
      this.isEmptySearch = true;
    }
    this.checkIfAllowToSendForm();
  }

  selectChild(child: Child): void {
    const selectedChildrens = this.invitationForm.get('childrenSelected').value;
    if (!selectedChildrens) {
      const newSelectedChildren: number[] = [];
      newSelectedChildren.push(child.childId);
      this.invitationForm.get('childrenSelected').setValue(newSelectedChildren);
    }
    else {
      selectedChildrens.push(child.childId);
      this.invitationForm.get('childrenSelected').setValue(selectedChildrens);
    }
    this.filteredChildren = [];
    if (!this.selectedChildren.some(selectedChild => selectedChild.childId === child.childId)) {
      this.selectedChildren.push(child);
    }
    // this.selectedChildren.push(child);

    this.inputElement.nativeElement.value = '';
    this.checkIfAllowToSendForm();
    this.isShowDropdown = false;
  }


  removeChild(index: Child): void {
    const childIndex = this.selectedChildren.findIndex(child => child.childId === index.childId);
    this.selectedChildren.splice(childIndex, 1);
    const newChildrensList = this.selectedChildren.map(child => child.childId);
    this.invitationForm.get('childrenSelected').setValue(newChildrensList);
    this.checkIfAllowToSendForm();
  }

  onUpdateSuccess(message: string) {
    this.toastService.show(message, { classname: 'bg-success text-white', delay: 3000 });
  }
  onUpdateError(message: string) {
    this.toastService.show(message, { classname: 'bg-danger text-white', delay: 3000 });
  }

  saveChanges() {
    let sendInvitationDto: InvitationDto = {
      children: this.selectedChildren,
      thematicList: this.selectedThematic,
      purpose: this.invitationForm.get('purpose').value,
      sentDate: new Date(),
      proID: this.proId
    }

    this.utilsService.showSpinner();

    this.autonomyService.sendInvitation(sendInvitationDto).subscribe(
      response => {
        this.activeModal.close(response);
        this.onUpdateSuccess("Le questionnaire a bien été envoyé.");
        this.utilsService.hideSpinner();
      },
      error => {
        this.onUpdateError("Une erreur est survenue lors de l'envoie du questionnaire")
        this.utilsService.hideSpinner();
      }
    );
  }

  updateThematicCheckedStatus(thematicId: number, isChecked: boolean) {
    const thematic = this.autonomyData.thematicList.find(t => t.thematicId === thematicId);
    if (thematic) {
      thematic.checked = isChecked;
    }
  }

  checkAll() {
    this.allChecked = !this.allChecked;

    this.autonomyData.thematicList.forEach(thematic => {
      thematic.checked = this.allChecked;
      this.updateThematicCheckedStatus(thematic.thematicId, this.allChecked);

      if (this.allChecked) {
        if (!this.selectedThematic.some(t => t.thematicId === thematic.thematicId)) {
          this.selectedThematic.push({ ...thematic, checked: true });
        }
      } else {
        this.selectedThematic = [];
      }
    });

    this.checkIfAllowToSendForm();
  }


  cancel() {
    //remove all thematic style
    this.autonomyData.thematicList.forEach(thematic => {
      thematic.checked = false;
    });
    this.activeModal.dismiss('cancel');
  }

  showDropdown(): Boolean {
    this.isShowDropdown = true;
    this.isEmptySearch = true;
    
    return this.isShowDropdown;
  }
}
