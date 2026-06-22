// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID, NgModule } from '@angular/core';
import { SharedModule } from "../../shared/shared.module";
import { AllContactsComponent } from "../component/allContacts/all-contacts.component";
import { ContactsRoutingModule } from './contacts-routing.module';
import { ContactsHeaderComponent } from '../header/contacts-header/contacts-header.component';
import { ContactsComponent } from '../contacts.component';
import {AddContactsComponent} from "../component/modals/add-contacts/add-contacts.component";
import {ContactCardComponent} from "../component/contact-card/contact-card.component";
import {TagComponent} from "../../shared/component/tag/tag.component";
registerLocaleData(localeFr);

@NgModule({
    declarations: [
        ContactsComponent,
        AllContactsComponent,
        ContactsHeaderComponent,
        AddContactsComponent,
        ContactCardComponent
    ],
    imports: [
        SharedModule,
        ContactsRoutingModule
    ],
    exports: [
        ContactsHeaderComponent
    ],
    providers: [
        { provide: LOCALE_ID, useValue: 'fr' }
    ]
})
export class ContactsModule { }