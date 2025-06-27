// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit} from '@angular/core';
import {Contact} from '../../model/contacts.iterface';
import {ContactTypeEnum, FilterEnum} from "../../model/contacts-enums";
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {AddContactsComponent} from "../modals/add-contacts/add-contacts.component";
import {ContactService} from "../../service/contact.service";
import {TranslateService} from "@ngx-translate/core";
import {ToastService} from "../../../shared/services/toast.service";
import {AuthentificationService} from "../../../shared";
import {ChildService} from "../../../child/service/child.service";
import {SecurityService} from "../../../../security/service/oauth-security.service";

@Component({
  selector: 'app-all-contacts',
  templateUrl: './all-contacts.component.html',
  styleUrl: './all-contacts.component.scss'
})
export class AllContactsComponent implements OnInit {

  constructor(private contactService: ContactService,
    private modalService: NgbModal,
    private translate: TranslateService,
    private toastService: ToastService,
    private authentificationService: AuthentificationService,
    private securityService: SecurityService,
    private childService: ChildService
  ) { }

  contactsToShow: Contact[] = [];
  allContacts: Contact[] = null;
  filteredContacts: Contact[] = [];
  filterToApply: FilterEnum = null;
  error = false;

  ngOnInit() {
    this.contactService.currentCategoryToShow.subscribe((category: FilterEnum) => {
      this.filterToApply = category;
    });
    if(this.allContacts === null){
      this.loadContacts();
    }
  }

  computeContactsToShow(searchingValue: string): void {
    if(this.filterToApply === FilterEnum.ALL) {
        this.filteredContacts = this.allContacts;
    }
    else if(this.filterToApply === FilterEnum.NEED) {
      this.filteredContacts = [];
      this.allContacts.forEach(contact =>{
        if(contact.needTypes){
          contact.needTypes.forEach(needTypeObject => {
            const newContact = {...contact};
            newContact.needTypeToShow = needTypeObject.value
            this.filteredContacts.push(newContact);
          });
        }
      })
    }
    else{
      this.filteredContacts = this.allContacts.filter(contact => FilterEnum[contact.category as keyof typeof FilterEnum] === this.filterToApply);
    }
    this.searchContactCard(searchingValue);
    this.orderBy('contactName', 'asc');
  }

  loadContacts() {
    this.contactService.getContacts().subscribe(
        response => {
          //map string to enum
          response.forEach(contact => {
              contact.category = FilterEnum[contact.category as keyof typeof FilterEnum];
              contact.contactType = ContactTypeEnum[contact.contactType];
          });
          this.allContacts = response;
          this.computeContactsToShow(null);
        },
        error => {
          console.error("Error fetching contacts: ", error);
          this.error = true;
        }
    );
  }


  orderBy(fied: string, type: string){
    if (type === 'asc') {
      this.contactsToShow.sort((a, b) => a[fied].localeCompare(b[fied]));
    } else {
      this.contactsToShow.sort((a, b) => b[fied].localeCompare(a[fied]));
    }
  }

  searchContactCard(value: string) {
    if (value !== '' && value !== null) {
      this.contactsToShow = [];

      if(this.filterToApply === FilterEnum.NEED){
        this.contactsToShow = this.filteredContacts.filter(contact => contact.needTypeToShow.toLowerCase().includes(value.toLowerCase()));
      }
      else{
        this.contactsToShow = this.allContacts.filter(contact => contact.contactName.toLowerCase().includes(value.toLowerCase()));
      }
    } else {
      this.contactsToShow = this.filteredContacts;
    }
  }

  openAddContactModal() {
    const modalRef = this.modalService.open(AddContactsComponent, {
      backdrop: false,
      windowClass: 'custom-modal-position',
        size: 'lg',
    });
    modalRef.componentInstance.contactSend.subscribe((contactToAdd: Contact) => {
      this.contactService.saveOrEditContact(contactToAdd).subscribe(
        response => {
          if(response){
            this.loadContacts();
            this.modalService.dismissAll();
            this.toastService.success(this.translate.instant('contact.toaster.create.success'));
          }
          else{
            this.toastService.error(this.translate.instant('contact.toaster.create.error'));
            console.error("Error adding contact: ", response);
          }
        },
        error => {
          console.error("Error adding contact: ", error);
          this.toastService.error(this.translate.instant('contact.toaster.create.error'));
        }
      );
    });
  }

  //if the category is not translated, we use the value send by the backend
  getFormattedContactFunction(contactFunction: string ): string {
    const key = 'contact.contactFunction.' + contactFunction;
    const translated = this.translate.instant(key);

    // Fallback si la clé n'est pas traduite
    const isMissing = translated === key;
    const valueToUse = isMissing ? this.formatFallback(contactFunction) : translated;

    return this.capitalizeFirstLetter(valueToUse);
  }

  private formatFallback(value: string): string {
    // Exemple : convertit "SCHOOL_NURSE" en "School nurse"
    return this.capitalizeFirstLetter(value.replace(/_/g, ' ').toLowerCase());
  }

  capitalizeFirstLetter(strToCapitalize: string) {
    if(strToCapitalize === null || strToCapitalize === undefined) {
      return null;
    }
    return strToCapitalize.charAt(0).toUpperCase() + strToCapitalize.slice(1).toLowerCase()
  }

  deleteContact(contact: Contact) {
    this.contactService.deleteContact(contact).subscribe(
      response => {
        if(response){
          this.loadContacts();
          this.toastService.success(this.translate.instant('contact.toaster.delete.success'));
        }
        else {
            this.toastService.error(this.translate.instant('contact.toaster.delete.error'));
            console.error("Error deleting contact: ", response);
        }
      },
      error => {
        this.toastService.error(this.translate.instant('contact.toaster.delete.error'));
        console.error("Error deleting contact: ", error);
      }
    );
  }

  editContact(contact: Contact) {
    const modalRef = this.modalService.open(AddContactsComponent, {
      backdrop: false,
      windowClass: 'custom-modal-position',
      size: 'lg',
    });
    modalRef.componentInstance.contactToEdit = contact;
    modalRef.componentInstance.contactSend.subscribe((contactToEdit: Contact) => {
      this.contactService.saveOrEditContact(contactToEdit).subscribe(
        response => {
          if(response){
            this.loadContacts();
            this.modalService.dismissAll();
            this.toastService.success(this.translate.instant('contact.toaster.update.success'));
          }
          else {
            this.toastService.error(this.translate.instant('contact.toaster.update.error'));
            console.error("Error editing contact: ", response);
          }
        },
        error => {
            this.toastService.error(this.translate.instant('contact.toaster.update.error'));
          console.error("Error editing contact: ", error);
        }
      );
    });
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  getHeaderTitle() {
    const currUser = this.securityService.getConnectedUser();
    if (this.childService.isRoleChild(currUser)) {
      return "Mes contacts";
    } else {
      return "Contacts";
    }
  }

  getSearchingLabel() {
    if(this.filterToApply === FilterEnum.NEED){
        return this.translate.instant('contact.labels.search.need');
    }
    else{
        return this.translate.instant('contact.labels.search.contact');
    }
  }
}

