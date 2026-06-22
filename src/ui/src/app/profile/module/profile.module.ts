// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {DatePipe, registerLocaleData} from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID, NgModule } from '@angular/core';
import { SharedModule } from "../../shared/shared.module";
import { ProfileComponent } from '../component/profile.component';
import { ProfileRoutingModule } from './profile-routing.module';
import {FicheIdentiteComponent} from "../component/fiche-identite/fiche-identite.component";
import {
  EditEducationModalComponent
} from "../component/fiche-identite/popup/edit-education-modal/edit-education-modal.component";
import {MembreModalComponent} from "../component/fiche-identite/popup/membre-modal/membre-modal.component";
import {
  EditHealthyModalComponent
} from "../component/fiche-identite/popup/edit-healthy-modal/edit-healthy-modal.component";
import {SuiviModalComponent} from "../component/fiche-identite/popup/suivi-modal/suivi-modal.component";
import {
  EditHobbiesModalComponent
} from "../component/fiche-identite/popup/edit-hobbies-modal/edit-hobbies-modal.component";
import {LoisirModalComponent} from "../component/fiche-identite/popup/loisir-modal/loisir-modal.component";
import { HabitudesComponent } from '../component/habitudes/habitudes.component';
import { EditSleepModalComponent } from '../component/habitudes/popup/edit-sleep-modal/edit-sleep-modal.component';
import { EditHygieneModalComponent } from '../component/habitudes/popup/edit-hygiene-modal/edit-hygiene-modal.component';
import { EditMealModalComponent } from '../component/habitudes/popup/edit-meal-modal/edit-meal-modal.component';
import {FamilleComponent} from "../component/famille/famille.component";
import {PersonnaliteComponent} from "../component/personnalite/personnalite.component";
import {
  EditCenterOfInterestModalComponent
} from "../component/personnalite/popup/edit-center-of-interest-modal/edit-center-of-interest-modal.component";
import {
  EditCaractereOfChildModalComponent
} from "../component/personnalite/popup/edit-caractere-of-child-modal/edit-caractere-of-child-modal.component";
import {
  EditMyCaractereModalComponent
} from "../component/personnalite/popup/edit-my-caractere-modal/edit-my-caractere-modal.component";
import { LifePathModalComponent } from '../component/life-path/popup/life-path-modal/life-path-modal.component';
import { LifePathComponent } from '../component/life-path/life-path.component';
import {EditFamilleModalComponent} from "../component/famille/popup/edit-famille-modal/edit-famille-modal.component";
import {FamilleModalComponent} from "../component/famille/popup/famille-modal/famille-modal.component";
import { EditEventModalComponent } from '../component/life-path/popup/edit-event-modal/edit-event-modal.component';
import { ProfileHeaderComponent } from '../component/header/profile-header.component';
import {LifePathEventCardComponent} from "../component/life-path/life-path-event-card/life-path-event-card.component";
import {TagComponent} from "../../shared/component/tag/tag.component";
import {LinkComponent} from "../../shared/component/link/link.component";
import {VerticalTabComponent} from "../../shared/component/vertical-tab/vertical-tab.component";
registerLocaleData(localeFr);

@NgModule({
    declarations: [
        ProfileComponent,
        FicheIdentiteComponent,
        LifePathComponent,
        EditEducationModalComponent,
        EditHealthyModalComponent,
        MembreModalComponent,
        SuiviModalComponent,
        EditHobbiesModalComponent,
        LoisirModalComponent,
        FamilleComponent,
        HabitudesComponent,
        EditSleepModalComponent,
        EditHygieneModalComponent,
        EditMealModalComponent,
        PersonnaliteComponent,
        EditCenterOfInterestModalComponent,
        EditCaractereOfChildModalComponent,
        EditMyCaractereModalComponent,
        LifePathModalComponent,
        EditFamilleModalComponent,
        FamilleModalComponent,
        ProfileHeaderComponent,
        EditEventModalComponent,
        LifePathEventCardComponent
    ],
    imports: [
        SharedModule,
        ProfileRoutingModule
    ],
    exports: [
        EditSleepModalComponent,
        ProfileHeaderComponent
    ],
    providers: [
        {provide: LOCALE_ID, useValue: 'fr'},
        DatePipe
    ]
})
export class ProfileModule { }