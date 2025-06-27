// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from "@angular/core";
import { RouterModule, Routes } from "@angular/router";
import { ProfileComponent } from "../component/profile.component";
import {FicheIdentiteComponent} from "../component/fiche-identite/fiche-identite.component";
import {FamilleComponent} from "../component/famille/famille.component";
import {PersonnaliteComponent} from "../component/personnalite/personnalite.component";
import {HabitudesComponent} from "../component/habitudes/habitudes.component";
import {LifePathComponent} from "../component/life-path/life-path.component";

const routes: Routes = [
  {
    path: '',
    component: ProfileComponent,
    children: [
      { path: '', redirectTo: 'fiche-identite', pathMatch: 'full' }, // Redirection par défaut
      { path: 'fiche-identite', component: FicheIdentiteComponent },
      { path: 'famille', component: FamilleComponent },
      { path: 'personnalite', component: PersonnaliteComponent },
      { path: 'habitudes', component: HabitudesComponent },
      { path: 'parcours', component: LifePathComponent },
    ],
  },
];



@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class ProfileRoutingModule { }