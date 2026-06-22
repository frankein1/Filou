// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { LOCALE_ID,NgModule } from '@angular/core';
import { registerLocaleData, CommonModule } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { SharedModule } from "../../shared/shared.module";
import { ReactiveFormsModule } from '@angular/forms';
import {OrganisationRoutingModule} from "./structure-routing.module";
import {ProfileModule} from "../../profile/module/profile.module";
import {PopupProfessionalsComponent} from "../components/modal-professional/popup-professionals.component";
import { DeleteProfessionalModalComponent } from '../components/modal-delete-professional/modal-delete-professional.component';
import { StructureProfessionalsComponent } from '../components/list-professionals/structure-professionals.component';
import { StructureComponent } from '../structure.component';
import { ModalCreateUpdateStructureComponent } from '../components/modal-unit/modal-create-rename-structure.component';
registerLocaleData(localeFr);

@NgModule({
    declarations: [
        StructureComponent,
        StructureProfessionalsComponent,
        PopupProfessionalsComponent,
        DeleteProfessionalModalComponent,
        ModalCreateUpdateStructureComponent
    ],
    imports: [
        CommonModule,
        SharedModule,
        OrganisationRoutingModule,
        ReactiveFormsModule,
        ProfileModule
    ],
    exports: [
    ],
    providers: [
        { provide: LOCALE_ID, useValue: 'fr' }
    ]
})
export class OrganisationModule { }
