// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {CommonModule, registerLocaleData} from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID, NgModule } from '@angular/core';
import {NgbDropdownModule} from "@ng-bootstrap/ng-bootstrap";
import {SharedModule} from "../../shared/shared.module";
import {ListChildFormComponent} from "../professional/list-child-form/list-child-form.component";
import { AutonomieRoutingModule } from './autonomie-routing.module';
import { InvitationFormComponent } from '../popup/invitation-form/invitation-form.component';
import { ReactiveFormsModule } from '@angular/forms';
import {AnswerFormIntroComponent} from "../child/answer-form-intro/answer-form-intro.component";
import {AnswerFormBackBtnComponent} from "../child/answer-form-back-btn/answer-form-back-btn.component";
import {AnswerFormEditComponent} from "../child/answer-form-edit/answer-form-edit.component";
import {AnswerFormListingComponent} from "../child/answer-form-listing/answer-form-listing.component";
import { TranslateModule } from '@ngx-translate/core';
import {RouterModule} from "@angular/router";
import {AutonomieHeaderComponent} from "../child/autonomie-header/autonomie-header.component";
import {AnswerFormViewComponent} from "../common/answer-form-view/answer-form-view.component";
import {AnswerFormBaseCardComponent} from "../child/answer-form-base-card/answer-form-base-card.component";
import {AnswerFormIntroCardComponent} from "../child/answer-form-intro-card/answer-form-intro-card.component";
import {ThematicRecapComponent} from "../child/answer-form-edit/thematic-recap/thematic-recap.component";
import {
    AnswerFormEditAnswerComponent
} from "../child/answer-form-edit/answer-form-edit-answer/answer-form-edit-answer.component";
import {TagComponent} from "../../shared/component/tag/tag.component";
import {LinkComponent} from "../../shared/component/link/link.component";
import {TableComponent} from "../../shared/component/table/table.component";
registerLocaleData(localeFr);

@NgModule({
    declarations: [
        ListChildFormComponent,
        InvitationFormComponent,
        AnswerFormIntroComponent,
        AnswerFormBackBtnComponent,
        AnswerFormEditComponent,
        AnswerFormListingComponent,
        AnswerFormViewComponent,
        AnswerFormIntroCardComponent,
        ThematicRecapComponent,
        AnswerFormBaseCardComponent,
        AutonomieHeaderComponent,
        AnswerFormEditAnswerComponent
    ],
    imports: [
        CommonModule,
        SharedModule,
        AutonomieRoutingModule,
        ReactiveFormsModule,
        TranslateModule,
        RouterModule,
        NgbDropdownModule
    ],
    providers: [
        { provide: LOCALE_ID, useValue: 'fr' }
    ]
})
export class AutonomieModule { }