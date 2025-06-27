// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from "@angular/core";
import { RouterModule, Routes } from "@angular/router";
import { SouvenirComponent } from "../souvenir.component";
import { AlbumListComponent } from "../component/album-list/album-list.component";
import { SouvenirListComponent } from "../component/souvenir-list/souvenir-list.component";
import { AlbumDetailComponent } from "../component/album-details/album-detail.component";
import { SouvenirDetailComponent } from "../component/souvenir-detail/souvenir-detail.component";

const routes: Routes = [
  {
    path: '',
    component: SouvenirComponent,
    children: [
      { path: '', redirectTo: 'album-list', pathMatch: 'full' }, 
      { path: 'album-list', component: AlbumListComponent },
      { path: 'album-detail', component: AlbumDetailComponent },
      { path: 'souvenir-list', component: SouvenirListComponent },
      { path: 'souvenir-detail', component: SouvenirDetailComponent }
    ],
  },
];



@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class SouvenirRoutingModule { }