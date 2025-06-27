// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { LOCALE_ID,NgModule } from '@angular/core';
import { registerLocaleData, CommonModule } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { SharedModule } from "../../shared/shared.module";
import { ReactiveFormsModule } from '@angular/forms';
import {OrganisationRoutingModule} from "./organisation-routing.module";
import {PopupSelectionComponent} from "../composant/popup-selection/popup-selection.component";
import {MonServiceComponent} from "../composant/mon-service/mon-service.component";
import {MonStructureComponent} from "../composant/mon-structure/mon-structure.component";
import {ProfileModule} from "../../profile/module/profile.module";
import {ListEncadrentsComponent} from "../composant/list-encadrents/list-encadrents.component";
import {ListEnfantsComponent} from "../composant/list-enfants/list-enfants.component";
import {PopupAddUpdateEducaComponent} from "../composant/popup-add-update-educa/popup-add-update-educa.component";
import { DeleteEducatorModalComponent } from '../composant/delete-educator-modal/delete-educator-modal.component';
import { OrganisationHeaderComponent } from '../composant/header/organisation-header.component';
registerLocaleData(localeFr);

@NgModule({
    declarations: [
        OrganisationHeaderComponent,
        PopupSelectionComponent,
        MonServiceComponent,
        MonStructureComponent,
        ListEncadrentsComponent,
        ListEnfantsComponent,
        PopupAddUpdateEducaComponent,
        DeleteEducatorModalComponent
    ],
    imports: [
        CommonModule,
        SharedModule,
        OrganisationRoutingModule,
        ReactiveFormsModule,
        ProfileModule
    ],
    exports: [
        OrganisationHeaderComponent
    ],
    providers: [
        { provide: LOCALE_ID, useValue: 'fr' }
    ]
})
export class OrganisationModule { }
