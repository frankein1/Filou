// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, OnInit, Output, ViewEncapsulation} from '@angular/core';
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {AbstractControl, FormBuilder, FormGroup, ValidatorFn, Validators} from "@angular/forms";
import {
    ContactCategoryEnum,
    ContactFunction,
    ContactFunctionList,
    ContactTypeEnum,
    FilterEnum
} from "../../../model/contacts-enums";
import {Contact, NeedTypeItemDto} from "../../../model/contacts.iterface";
import {ToastService} from "../../../../shared/services/toast.service";
import {ContactService} from "../../../service/contact.service";
import {NgSelectComponent} from "@ng-select/ng-select";
import { requiredNotBlankValidator } from 'src/app/shared/validators/notBlankValidator';
@Component({
  selector: 'app-add-contacts',
  templateUrl: './add-contacts.component.html',
  styleUrl: './add-contacts.component.scss'
})
export class AddContactsComponent implements OnInit {
    @Output() contactSend = new EventEmitter<Contact>();
    @Input() contactToEdit: Contact;

    contactForm: FormGroup = null;
    entityForm: FormGroup = null;

    needTypeToSelectContact: NeedTypeItemDto[] = [];
    needTypeToSelectEntity: NeedTypeItemDto[] = [];
    needTypeListFromDB: NeedTypeItemDto[] = [];

    //choose the contact type
    contactTypeSelected: ContactTypeEnum = ContactTypeEnum.PERSON;

    protected setContactTypeSelected(type: ContactTypeEnum) {
        this.contactTypeSelected = type;
    }

    //arrow animation
    isFunctionOpen: boolean;
    isCategoryOpen: boolean;
    isNeedTypeOpen: boolean;

    protected readonly ContactTypeEnum = ContactTypeEnum;
    protected readonly FilterEnum = FilterEnum;
    protected functionsForCategory: ContactFunction[] = [];
    protected readonly ContactCategoryEnum = ContactCategoryEnum;

    constructor(
      private modalService: NgbModal,
      private fb: FormBuilder,
      private toastService: ToastService,
      private contactService: ContactService
    ) {}

    ngOnInit() {
        this.contactService.getNeedTypeList().subscribe((response) => {
            this.needTypeListFromDB = [...response];
            this.needTypeToSelectEntity = [...response];
            this.needTypeToSelectContact = [...response];
            this.initForms();
            if(this.contactToEdit) {
                this.setContactTypeSelected(this.contactToEdit.contactType);
            }
        });
    }

    close() {
        this.modalService.dismissAll();
    }

    saveContact() {
        // Check if the form is valid
        if(this.contactTypeSelected === ContactTypeEnum.PERSON && !this.contactForm.valid) {
            this.toastService.error("Formulaire invalide");
            return;
        }
        else if(this.contactTypeSelected === ContactTypeEnum.ENTITY && !this.entityForm.valid) {
            this.toastService.error("Formulaire invalide");
            return;
        }
        if(this.contactTypeSelected === ContactTypeEnum.ENTITY) {
            const needTypeToSend = this.entityForm.get("needType").value;

            const entityToAdd: Contact = {
                id: this.contactToEdit == null ? null : this.contactToEdit.id,
                contactType: ContactTypeEnum.ENTITY,
                denomination: this.capitalizeFirstLetter(this.entityForm.value.denomination),
                category: this.entityForm.value.category,
                phoneNumber: this.entityForm.value.phoneNumber,
                url: this.entityForm.value.url,
                isFavorite: this.entityForm.value.isFavorite,
                firstName: null,
                lastName: null,
                contactName: null,
                function: null,
                reportingStructure: null,
                mobilePhone: null,
                workPhone: null,
                email: null,
                needTypes: needTypeToSend,
                needTypeToShow: null,
                generic: false
            }
            this.contactSend.emit(entityToAdd);
            return;
        }
        else if(this.contactTypeSelected === ContactTypeEnum.PERSON) {
            const needTypeToSend= this.contactForm.get("needType").value;
            const contactToAdd: Contact = {
                id: this.contactToEdit == null ? null : this.contactToEdit.id,
                contactType: ContactTypeEnum.PERSON,
                firstName: this.capitalizeFirstLetter(this.contactForm.value.firstName),
                lastName: this.capitalizeFirstLetter(this.contactForm.value.lastName),
                contactName: null,
                function: this.contactForm.value.function,
                reportingStructure: this.capitalizeFirstLetter(this.contactForm.value.structure),
                phoneNumber: this.contactForm.value.phoneNumber,
                mobilePhone: null,
                workPhone: null,
                email: this.contactForm.value.email,
                category: this.contactForm.value.category,
                needTypes: needTypeToSend,
                needTypeToShow: null,
                isFavorite: this.contactForm.value.isFavorite,
                generic: false,
                url: null,
                denomination: null
            }
            this.contactSend.emit(contactToAdd);
            return;
        }
    }

    private initForms() {
        this.contactForm = this.fb.group({
            firstName: [null, [requiredNotBlankValidator()]],
            lastName: [null, [requiredNotBlankValidator()]],
            function: [null, [Validators.required]],
            structure: [null],
            phoneNumber: [null, [Validators.required, this.frenchPhoneValidator()]],
            email: [null, [this.customEmailValidator()]],
            category: [null, [Validators.required]],
            needType: [null],
            isFavorite: [false],
        });

        this.entityForm = this.fb.group({
            denomination: [null, [requiredNotBlankValidator()]],
            category: [null, [Validators.required]],
            phoneNumber: [null, [this.frenchPhoneValidator()]],
            url: [null, [Validators.required]],
            needType: [null],
            isFavorite: [false]
        });

        if (this.contactToEdit && this.contactToEdit.contactType === ContactTypeEnum.PERSON) {
            this.contactForm.patchValue({
                firstName: this.contactToEdit.firstName,
                lastName: this.contactToEdit.lastName,
                function: this.contactToEdit.function,
                structure: this.contactToEdit.reportingStructure,
                phoneNumber: this.contactToEdit.phoneNumber,
                email: this.contactToEdit.email,
                category: this.contactToEdit.category,
                needType: this.contactToEdit.needTypes,
                isFavorite: this.contactToEdit.isFavorite
            });
            this.functionsForCategory = ContactFunctionList.filter(
                f => f.category === this.contactToEdit.category
            );
        }

        if(this.contactToEdit && this.contactToEdit.contactType === ContactTypeEnum.ENTITY) {
            this.entityForm.patchValue({
                denomination: this.contactToEdit.denomination,
                category: this.contactToEdit.category,
                phoneNumber: this.contactToEdit.phoneNumber,
                url: this.contactToEdit.url,
                needType: this.contactToEdit.needTypes,
                isFavorite: this.contactToEdit.isFavorite
            });
        }

        this.updateNeedSelection();
    }

    checkSelection($event: Event) {
          const selectClicked = $event.currentTarget as HTMLInputElement;
          const type = selectClicked.id.split("-")[1];

          switch (type) {
              case "function":
                    this.isFunctionOpen = !this.isFunctionOpen;
                    break;
              case "category":
                    this.isCategoryOpen = !this.isCategoryOpen;
                    break;
              case "needtype":
                    this.isNeedTypeOpen = !this.isNeedTypeOpen;
                    break;
              default:
                console.error("Unknown type");
                break;
          }
      }

    canSaveContact() {
        if(this.contactTypeSelected === ContactTypeEnum.PERSON && this.contactForm) {
            return this.contactForm.valid;
        }
        else if(this.contactTypeSelected === ContactTypeEnum.ENTITY && this.entityForm) {
            return this.entityForm.valid;
        }
        return false;
    }

    frenchPhoneValidator(): ValidatorFn {
        return (control: AbstractControl): { [key: string]: any } | null => {
            const value = control.value;

            if (!value || value.trim() === '') {
                return null; // Ne valide que si le champ est rempli
            }

            const cleaned = value.replace(/[\s.-]/g, '');
            const frenchPhoneRegex = /^(?:(?:\+33|0033)[1-9]\d{8}|0[1-9]\d{8})$/;

            return frenchPhoneRegex.test(cleaned) ? null : { frenchPhone: true };
        };
    }
    customEmailValidator(): ValidatorFn {
        return (control: AbstractControl): { [key: string]: any } | null => {
            const value = control.value;

            if (!value || value.trim() === '') {
                return null; // Ne valide que si le champ est rempli
            }

            const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
            return emailRegex.test(value) ? null : { email: true };
        };
    }

    capitalizeFirstLetter(strToCapitalize: string) {
          if(strToCapitalize === null || strToCapitalize === undefined) {
                return null;
          }
        return strToCapitalize.charAt(0).toUpperCase() + strToCapitalize.slice(1).toLowerCase()
    }

    computeContactFunction(event) {
        this.checkSelection(event);
        this.functionsForCategory = ContactFunctionList.filter(f => f.category === this.contactForm.get('category')?.value);
        //reset the function value
        this.contactForm.get('function')?.setValue(null);
    }

    getModalTitle() {
        return this.contactToEdit == null && this.contactToEdit == null ? "Ajouter un contact" : "Modifier le contact";
    }

    getButtonLabel() {
        return this.contactToEdit == null && this.contactToEdit == null ? "Ajouter" : "Modifier";
    }

    isFormMandatory(value: string) {
        if(this.contactTypeSelected === ContactTypeEnum.PERSON) {
            const validator = this.contactForm.get(value).validator({} as AbstractControl);
            if (validator && validator.required) {
                return true;
            }
        }
        else if(this.contactTypeSelected === ContactTypeEnum.ENTITY) {
            const validator = this.entityForm.get(value).validator({} as AbstractControl);
            if (validator && validator.required) {
                return true;
            }
        }
        return false;
    }

    updateNeedSelection(){
        if(this.contactToEdit === null){return;}
        else{
            if(this.contactToEdit.contactType === ContactTypeEnum.PERSON) {
                this.needTypeToSelectContact = [...this.needTypeListFromDB];
                this.contactToEdit.needTypes.forEach(needTypeFromContactEdit => {
                    this.needTypeToSelectContact.forEach(needTypeInSelectContact => {
                        if(needTypeInSelectContact.key === needTypeFromContactEdit.key) {
                            const indexToRemove = this.needTypeToSelectContact.indexOf(needTypeInSelectContact);
                            if (indexToRemove !== -1) {this.needTypeToSelectContact.splice(indexToRemove, 1);}
                        }
                    })
                });
            }
            else if(this.contactToEdit.contactType === ContactTypeEnum.ENTITY) {
                this.needTypeToSelectEntity = [...this.needTypeListFromDB];
                this.contactToEdit.needTypes.forEach(needType => {
                    this.needTypeToSelectEntity.forEach(needTypeInSelectEntity => {
                        if(needTypeInSelectEntity.key === needType.key) {
                            const indexToRemove = this.needTypeToSelectEntity.indexOf(needTypeInSelectEntity);
                            if (indexToRemove !== -1) {this.needTypeToSelectEntity.splice(indexToRemove, 1);}
                        }
                    });
                });
            }
        }
    }

    computeNeedType($event: { key: string; value: string }[], type: ContactTypeEnum) {
        if(this.contactTypeSelected !== ContactTypeEnum.PERSON && this.contactTypeSelected !== ContactTypeEnum.ENTITY) {
            return;
        }
        if(type === ContactTypeEnum.ENTITY) {
            this.needTypeToSelectEntity = [...this.needTypeListFromDB];
            if($event.length === 0){
                this.entityForm.get("needType").setValue(null);
            }
            $event.forEach(event => {
                this.needTypeToSelectEntity.forEach(selectedNeedType => {
                    if(selectedNeedType.key === event.key) {
                        const indexToRemove = this.needTypeToSelectEntity.indexOf(selectedNeedType);
                        if (indexToRemove !== -1) {this.needTypeToSelectEntity.splice(indexToRemove, 1);}
                    }
                });
            });
        }
        else if(type === ContactTypeEnum.PERSON) {
            this.needTypeToSelectContact = [...this.needTypeListFromDB];
            if($event.length === 0){
                this.contactForm.get("needType").setValue(null);
            }
            $event.forEach(event => {
                this.needTypeToSelectContact.forEach(selectedNeedType => {
                    if(selectedNeedType.key === event.key) {
                        const indexToRemove = this.needTypeToSelectContact.indexOf(selectedNeedType);
                        if (indexToRemove !== -1) {this.needTypeToSelectContact.splice(indexToRemove, 1);}
                    }
                });
            });
        }
    }

    protected toggleSelect(selectRef: NgSelectComponent) {
        if (selectRef.isOpen) {
            selectRef.close();
        } else {
            selectRef.open();
        }
    }
}
