// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, Output} from '@angular/core';
import {Contact, NeedTypeItemDto} from "../../model/contacts.iterface";
import {AuthentificationService} from "../../../shared";
import {TranslateService} from "@ngx-translate/core";
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {ContactService} from "../../service/contact.service";
import {ContactTypeEnum, FilterEnum, NeedEntityTypeEnum} from "../../model/contacts-enums";
import {TagColor, TagSize} from "../../../shared/constants/tag.enum";

@Component({
  selector: 'app-contact-card',
  templateUrl: './contact-card.component.html',
  styleUrl: './contact-card.component.scss'
})
export class ContactCardComponent {
  constructor(
      private authentificationService: AuthentificationService,
      private translate: TranslateService,
      private modalService: NgbModal,
      private contactService: ContactService,
  ) {
  }

  @Input() contact: Contact;
  @Output() editContactSignal = new EventEmitter<Contact>();
  @Output() deleteContactSignal = new EventEmitter<Contact>();
  currentFilterType: FilterEnum = null;

  ngOnInit() {
    this.contactService.currentCategoryToShow.subscribe((category: FilterEnum) => {
      this.currentFilterType = category;
    });
    //for the first load
    this.currentFilterType = this.contactService.getCurrentCategoryValue();
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  translateKey(key: string): string {
    const translated = this.translate.instant(key);
    // Fallback si la clé n'est pas traduite
    if (translated === key) {
      return '';
    }
    return translated;
  }

  editContact(contact: Contact) {
    this.editContactSignal.emit(contact);
  }

  deleteContact(contact: Contact) {
    this.deleteContactSignal.emit(contact);
  }

  getFormattedContactFunction(contactFunction: string ): string {
    if(!contactFunction) {
        return '';
    }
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
    if(strToCapitalize === null || strToCapitalize === undefined) {return null;}
    return strToCapitalize.charAt(0).toUpperCase() + strToCapitalize.slice(1).toLowerCase()
  }

  atLeastOnePhone(contact: Contact) {
    return contact.workPhone != null || contact.mobilePhone != null || contact.phoneNumber != null;
  }

  protected readonly FilterEnum = FilterEnum;
  protected readonly NeedEntityTypeEnum = NeedEntityTypeEnum;

  getTagText() {
    if(this.contact.url){
        return this.translateKey('contact.tags.link');
    } else {
        return this.translateKey('contact.tags.contact');
    }
  }

  protected readonly ContactTypeEnum = ContactTypeEnum;

  getNeedSentence(needType: NeedTypeItemDto[]) {
    if(needType.length === 1){
      return needType[0].value;
    }
    if(needType.length > 1){
      //randomly select one of the need type
        const randomIndex = Math.floor(Math.random() * needType.length);
        const randomNeedType = needType[randomIndex];
        return randomNeedType.value;
    }
  }

  protected readonly TagSize = TagSize;

  getTagColorFromCategory(category: string) {
    switch (category){
      case 'ASE':
        return TagColor.PURPLE;
      case 'HEALTH':
        return TagColor.GREEN1;
      case 'SCHOOLING':
        return TagColor.PINK;
      case 'UTILS':
        return TagColor.RED;
      case 'ADMINISTRATIVE':
        return TagColor.BLUE;
      default:
          return TagColor.ORANGE;
    }
  }
}