// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, Input, OnInit, ViewChild } from '@angular/core';
import { NgbActiveModal } from "@ng-bootstrap/ng-bootstrap";
import { FormBuilder, FormGroup, Validators } from "@angular/forms";
import { AuthentificationService, UtilsService } from "../../../shared";
import { StructureService } from "../../service/structure.service";
import { ToastService } from "../../../shared/services/toast.service";
import { Child, Profile, User, UserProfile } from 'src/app/shared/models/user';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { UserService } from 'src/app/shared/services/userService';
import { Router } from '@angular/router';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { NavigationEnum } from "../../../shared/constants/navigation.enum";
import { NavigationService } from "../../../shared/services/navigation.service";
import { Structure } from 'src/app/shared/models/structure-dto';
import { ProfessionalStructureDto } from 'src/app/admin/service/professional-structure-dto';
import { Profiles } from 'src/app/shared/constants/profiles';
import { of } from 'rxjs';

@Component({
    selector: 'app-popup-professionals',
    templateUrl: './popup-professionals.component.html',
    styleUrl: './popup-professionals.component.scss'
})
export class PopupProfessionalsComponent implements OnInit {

    @Input() professionalData: ProfessionalStructureDto;
    @Input() structure: Structure;
    
    editMode = false;
    formGroup: FormGroup;
    user: User;
    children: Child[] = [];
    filteredChildren: Child[] = [];
    selectedChildren: Child[] = [];
    professionalId;
    isShowDropdown: boolean = false;
    isProfileOpen = false;
    allProfile : Profile[] = [];
    errorMessage: string;
    alreadyExisingProfessional: ProfessionalStructureDto;

    constructor(public activeModal: NgbActiveModal,
        private fb: FormBuilder,
        private securityService: SecurityService,
        private organisationService: StructureService,
        private toastService: ToastService,
        private utilsService: UtilsService,
        private authentificationService: AuthentificationService
    ) {
    }

    ngOnInit(): void {
        this.user = this.securityService.getConnectedUser();
        this.editMode = this.professionalData != null;
        this.initProfessionalForm();
        this.loadProfiles();
        
        this.fillFormWithExistingData();
        this.disableAdminRights();

        
    }

    fillFormWithExistingData() {
        if (this.professionalData) {
            this.formGroup.patchValue(this.professionalData);
            this.professionalId = this.professionalData.professionalId
            this.selectedChildren = this.professionalData.children
            this.selectedChildren.forEach(child => {
              child.name = child.person.firstAndLastName;
              this.children = this.children.filter(c => c.childId !== child.childId);
            });
            this.formGroup.get("children").setValue([])
            this.formGroup.patchValue({
                droitsGestion: this.professionalData.droitsGestion
            });
        }
    }

    emailChanged() {
        if (this.alreadyExisingProfessional) {
            this.removeAlreadyExistingProfessional();
        }
    }

    get profiles(){
        if (this.alreadyExisingProfessional) {
            return this.allProfile.filter(p => p.code == this.alreadyExisingProfessional.profileCode)
        } else if (this.editMode && this.professionalData) {
            return this.allProfile.filter(p => p.code == this.professionalData.profileCode || p.visible)
        } else {
            return this.allProfile.filter(p => p.visible);
        }
    }

    loadProfiles() {
        this.organisationService.getProfiles().subscribe(profiles => {
            this.allProfile = profiles;
            this.fillFormWithExistingData();
        });
    }

    initProfessionalForm() {
        var personalDataDisabled = false;
        if (this.professionalData?.sourceDepartment) {
            personalDataDisabled = true;
        }
        const formConfig: any = {
            professionalFirstName: [{ value: '', disabled: personalDataDisabled }, [Validators.required, Validators.maxLength(49)]],
            professionalLastName: [{ value: '', disabled: personalDataDisabled }, [Validators.required, Validators.maxLength(63)]],
            professionalEmail: [{ value: '', disabled: personalDataDisabled }, [Validators.required, Validators.maxLength(63), Validators.email]],
            droitsGestion: [false],
            profileCode: [null, [Validators.required]],
            city: ['', [Validators.maxLength(99)]],
            children: [],
        };
        this.formGroup = this.fb.group(formConfig);
        
        this.setupEmailExistingCheck();
    }

    setupEmailExistingCheck() {
         if (!this.editMode) {
            this.formGroup.get('professionalEmail').valueChanges.pipe(
                debounceTime(500),
                distinctUntilChanged(),
                switchMap(term => {
                    this.errorMessage = null;
                    const data : ProfessionalStructureDto = {
                        professionalEmail: this.formGroup.get('professionalEmail')?.value,
                        structureId : this.structure.id
                    }
                    return this.organisationService.getExistingProfessional(data);
                })
            ).subscribe(response => {
                this.removeAlreadyExistingProfessional();
                if (response.message === "USER_EXISTS" && response.professional) {
                    this.disableFieldsUserExists(response.professional);
                }
                if (response.error) {
                     this.errorMessage = "Impossible de créer le professionnel : " + response.message;
                }
            });
        }
    }

    fakeSearch(q: string) {
    // remplace par: return this.api.search(q)
    return of(`Résultats pour "${q}"`);
  }
  
    isRoleStructureManager() : boolean{
        return this.professionalData && this.professionalData.profileCode === UserProfile.ManagerStructure;
    }

    cancel() {
        this.activeModal.dismiss('cancel');
    }

    canSave(): boolean {
        return this.formGroup.valid;
    }

    getProfessionalFormData(): ProfessionalStructureDto {
        return {
            professionalEmail: this.formGroup.get('professionalEmail')?.value,
            professionalFirstName : this.formGroup.get('professionalFirstName')?.value,
            professionalLastName : this.formGroup.get('professionalLastName')?.value,
            structureId : this.structure.id,
            professionalId : this.professionalId,
            profileCode: this.formGroup.get('profileCode')?.value,
            city: this.formGroup.get('city')?.value,
            droitsGestion : this.formGroup.get('droitsGestion')?.value,
            children : this.selectedChildren,
            sourceDepartment: false
        }
    }

    saveChanges() {
        this.formGroup.markAllAsTouched();
        this.utilsService.showSpinner();
        this.errorMessage = null;
        if (!this.formGroup.valid) {
            this.toastService.show('Veuillez corriger les erreurs dans le formulaire avant de continuer.',
                { classname: 'bg-danger text-light', delay: 5000 });
            return;
        }
        const proStructureDto = this.getProfessionalFormData();
        this.removeAlreadyExistingProfessional();
        this.organisationService.addUpdateProfessional(proStructureDto).subscribe({
            next: response => {
                if (response.error) {
                    this.errorMessage = "Impossible de créer le professionnel : " + response.message;
                    this.utilsService.hideSpinner();
                } else if (this.isConnectedUser()){ 
                    this.onAddSuccess("Le professionnel a été ajouté avec succès");
                    this.securityService.reloadUser().subscribe({
                         next: () => {
                             this.activeModal.close(response.message);
                            this.utilsService.hideSpinner();
                            window.location.reload();
                         }
                    });
                } else {
                    this.onAddSuccess("Action effectuée avec succès");
                    this.utilsService.hideSpinner();
                    this.activeModal.close(response.message);
                }
            },
            error: error => {
                const errorMessage = error.error || "Erreur lors de la sauvegarde des données.";
                console.error(errorMessage);
                this.activeModal.dismiss(errorMessage);
                this.onAddError(errorMessage);
                this.utilsService.hideSpinner();
            }
        });
    }

    removeAlreadyExistingProfessional() {
        if (this.alreadyExisingProfessional) {
            this.alreadyExisingProfessional = null;
            this.formGroup.get('professionalLastName').setValue('');
            this.formGroup.get('professionalFirstName').setValue('');
        }
        this.formGroup.get('professionalLastName').enable();
        this.formGroup.get('professionalFirstName').enable();
        this.formGroup.get('profileCode').enable();
    }

    disableFieldsUserExists(professional: ProfessionalStructureDto) {
        this.alreadyExisingProfessional = professional;
        this.formGroup.get('professionalLastName').setValue(professional.professionalLastName);
        this.formGroup.get('professionalLastName').disable();

        this.formGroup.get('professionalFirstName').setValue(professional.professionalFirstName);
        this.formGroup.get('professionalFirstName').disable();

        this.formGroup.get('profileCode').setValue(professional.profileCode);
        this.formGroup.get('profileCode').disable();
    }


    onAddSuccess(msg: any) {
        this.toastService.show(msg, { classname: 'bg-success text-white', delay: 5000 });
    }

    onAddError(msg: string) {
        this.toastService.show(msg, { classname: 'bg-danger text-white', delay: 5000 });
    }

    showDropdown(): Boolean {
        this.isShowDropdown = true;

        return this.isShowDropdown;
    }

    isShowCity() : boolean {
        return this.formGroup?.get('profileCode')?.value === UserProfile.FamilyAssistant;
    }

    isConnectedUser() : boolean {
        return !!this.professionalData?.userId && this.professionalData.userId === this.user?.idUser;
    }
    
    disableAdminRights(): void {
        if (this.professionalData != null) {
            if (this.professionalData.droitsGestion && this.professionalData.sourceDepartment ||
                 this.user?.idUser === this.professionalData.userId) {
                this.formGroup.get('droitsGestion')?.disable();
            } else {
                this.formGroup.get('droitsGestion')?.enable();
            }
        }
    }

    userHasPermission(permission: string): boolean {
        return this.authentificationService.userHasPermission(permission);
    }
}
