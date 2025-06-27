// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ListChildFormComponent } from '../professional/list-child-form/list-child-form.component';
import { AnswerFormListingComponent } from "../child/answer-form-listing/answer-form-listing.component";
import { AnswerFormIntroComponent } from "../child/answer-form-intro/answer-form-intro.component";
import { ThematicRecapComponent } from "../child/answer-form-edit/thematic-recap/thematic-recap.component";
import { AnswerFormEditComponent } from "../child/answer-form-edit/answer-form-edit.component";
import { AnswerFormViewComponent } from "../common/answer-form-view/answer-form-view.component";
import { AutonomyGuard } from 'src/security/service/autonomy-guard';

const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    canActivate: [AutonomyGuard],
    component: ListChildFormComponent
  },
  {
    path: 'liste-enfant',
    pathMatch: 'full',
    component: ListChildFormComponent
  },
  {
    path: 'liste-reponses',
    component: AnswerFormListingComponent,
    pathMatch: 'full'
  },
  {
    path: 'questionnaire/intro',
    component: AnswerFormIntroComponent
  },
  {
    path: 'questionnaire/reponse',
    component: AnswerFormEditComponent
  },
  {
    path: 'questionnaire/recapitulatif',
    component: ThematicRecapComponent
  },
  {
    path: 'voir',
    component: AnswerFormViewComponent,
    pathMatch: 'full'
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class AutonomieRoutingModule { }
