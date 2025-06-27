// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, Input, OnInit, ViewChild } from '@angular/core';
import { NgbActiveModal } from "@ng-bootstrap/ng-bootstrap";
import { FormBuilder, FormGroup, Validators } from "@angular/forms";
import { AuthentificationService, UtilsService } from "../../../shared";
import { OrganisationService } from "../../service/organisation.service";
import { ToastService } from "../../../shared/services/toast.service";
import { Child, User } from 'src/app/shared/models/user';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { UserService } from 'src/app/shared/services/userService';
import { ChildService } from 'src/app/child/service/child.service';
import { Router } from '@angular/router';
import { switchMap } from 'rxjs/operators';
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
    selector: 'app-popup-add-update-educa',
    templateUrl: './popup-add-update-educa.component.html',
    styleUrl: './popup-add-update-educa.component.scss'
})
export class PopupAddUpdateEducaComponent implements OnInit {
    @Input() educateurData: any;
    editMode = false;
    educateurForm: FormGroup;
    user: User;
    children: Child[] = [];
    @ViewChild('inputRef', { static: false }) inputElement!: ElementRef;
    isEmptySearch: boolean = false;
    filteredChildren: Child[] = [];
    selectedChildren: Child[] = [];
    titrePopup: string = '';
    titreEditPopup: string = '';
    professionalId;
    isShowDropdown: boolean = false;

    constructor(public activeModal: NgbActiveModal,
        private fb: FormBuilder,
        private securityService: SecurityService,
        private organisationService: OrganisationService,
        private toastService: ToastService,
        private utilsService: UtilsService,
        private authentificationService: AuthentificationService,
        private userService: UserService,
        private navigationService: NavigationService,
        private router: Router
    ) {
    }

    ngOnInit(): void {
        this.user = this.securityService.getConnectedUser();
        
        this.titrePopup = this.user?.structureType === 'STRUCTURE'
            ? 'popupEducateur.titre'
            : 'popupEducateur.titreAssis';
        this.titreEditPopup = this.user?.structureType === 'STRUCTURE'
            ? 'popupEducateur.titreEdit'
            : 'popupEducateur.titreEditAssis';

        this.initEducateurForm();
        this.loadChildren();

        if (this.educateurData) {
            this.educateurForm.patchValue(this.educateurData);
            this.editMode = true
            this.professionalId = this.educateurData.professionalId
            this.selectedChildren = this.educateurData.children
            this.educateurForm.get("children").setValue([])
            this.educateurForm.patchValue({
                droitsGestion: this.educateurData.droitsGestion
            });
        }
        this.isConnectedUser();
    }

    initEducateurForm() {
        const formConfig: any = {
            professionalFirstName: ['', [Validators.required, Validators.maxLength(49)]],
            professionalLastName: ['', [Validators.required, Validators.maxLength(63)]],
            professionalEmail: ['', [Validators.required, Validators.maxLength(63), Validators.email]],
            droitsGestion: [false],
            children: [],
        };

        if (this.user?.structureType === 'STRUCTURE') {
            formConfig.groupeVie = ['', [Validators.maxLength(99)]];
        } else {
            formConfig.city = ['', [Validators.maxLength(99)]];
        }
        this.educateurForm = this.fb.group(formConfig);
    }

    loadChildren() {
        this.organisationService.getChildOfStructure().subscribe(response => {
            this.children = response;
        });
    }

    afficherChamp(type: string): boolean {
        return this.user?.structureType === type;
    }

    cancel() {
        this.activeModal.dismiss('cancel');
    }

    canSave(): boolean {
        return this.educateurForm.dirty && this.educateurForm.valid;
    }

    getEducateurFormData(): any {
        return {
            ...this.educateurForm.value,
            structureId: this.user?.structureId,
            structureName: this.user?.structureName,
            structureType: this.user?.structureType,
            ...(this.editMode && { professionalId: this.professionalId })
        };
    }

    saveChanges() {
        this.educateurForm.markAllAsTouched();
        this.utilsService.showSpinner();

        if (!this.educateurForm.valid) {
            this.toastService.show('Veuillez corriger les erreurs dans le formulaire avant de continuer.',
                { classname: 'bg-danger text-light', delay: 5000 });
            return;
        }
        
        this.educateurForm.get("children").setValue(this.selectedChildren)

        const formData = this.getEducateurFormData();
        formData.droitsGestion = this.educateurForm.get('droitsGestion')?.value;

        this.inputElement.nativeElement.value = '';
        this.organisationService.addEducateurOrAssistant(formData).pipe(
            switchMap(response => {
                this.activeModal.close(response);
                this.onAddSuccess(response);
                this.utilsService.hideSpinner();
                // Launch reloadUser after addEducateurOrAssistant
                return this.securityService.reloadUser();
            })
        ).subscribe({
            next: user => {
                this.userService.publishUser();
                this.utilsService.hideSpinner();
                this.navigationService.relativeNavigateTo(NavigationEnum.ORGANISATION);
            },
            error: error => {
                const errorMessage = error.error || "Erreur lors de la sauvegarde des données.";
                console.error(errorMessage);
                this.activeModal.dismiss(errorMessage);
                this.onAddError(errorMessage);
                this.utilsService.hideSpinner();
                this.toastService.show("Erreur lors de la sélection de l'enfant", { classname: 'bg-danger text-light', delay: 5000 });
            }
        });
    }

    handleSearchChildren(value: string): void {
        if (value !== '') {
            this.isEmptySearch = false;
            this.filteredChildren = this.children.filter(child =>
                (child.person.firstAndLastName.split(' ')[0].toLowerCase().includes(value)
                    || child.person.firstAndLastName.split(' ')[1].toLowerCase().includes(value)) &&
                !this.selectedChildren.some(selected =>
                    selected.person.firstAndLastName === child.person.firstAndLastName)
            );
        } else {
            this.isEmptySearch = true;
        }
    }

    selectChild(child: Child): void {
        const selectedChildrens = this.educateurForm.get('children').value;
        if (!selectedChildrens) {
            const newSelectedChildren: number[] = [];
            newSelectedChildren.push(child.childId);
            this.educateurForm.get('children').setValue(newSelectedChildren);
        }
        else {
            selectedChildrens.push(child.childId);
            this.educateurForm.get('children').setValue(selectedChildrens);
        }
        this.filteredChildren = [];
        if (!this.selectedChildren.some(selectedChild => selectedChild.childId === child.childId)) {
            this.selectedChildren.push(child);
        }

        this.inputElement.nativeElement.value = '';
        this.educateurForm.markAsDirty();
        this.isShowDropdown = false;
    }

    removeChild(index: Child): void {
        const childIndex = this.selectedChildren.findIndex(child => child.childId === index.childId);
        this.selectedChildren.splice(childIndex, 1);
        this.educateurForm.get('children').setValue(this.selectedChildren);
        this.educateurForm.markAsDirty();
        this.isShowDropdown = false;
    }

    deleteAllChild() {
        this.selectedChildren = [];
        this.educateurForm.markAsDirty();
    }

    onAddSuccess(msg: any) {
        this.toastService.show(msg, { classname: 'bg-success text-white', delay: 3000 });
    }

    onAddError(msg: string) {
        this.toastService.show(msg, { classname: 'bg-danger text-white', delay: 3000 });
    }

    showDropdown(): Boolean {
        this.isShowDropdown = true;
        this.isEmptySearch = true;

        return this.isShowDropdown;
    }

    isConnectedUser(): void {

        if(this.educateurData.droitsGestion && this.educateurData.sourceDepartment || this.user.idUser === this.educateurData.userId){
            this.educateurForm.get('droitsGestion')?.disable();
        }else{
            this.educateurForm.get('droitsGestion')?.enable();
        }
    }

    userHasPermission(permission: string): boolean {
        return this.authentificationService.userHasPermission(permission);
    }
}
