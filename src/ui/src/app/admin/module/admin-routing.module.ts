// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from "@angular/core";
import { RouterModule, Routes } from "@angular/router";
import { AdminComponent} from "../admin.component";
import { AdminPermissionsComponent } from "../component/permissions/admin-permissions.component";
import { AdminChildAssociationComponent } from "../component/child-association/child-association.component";

const routes: Routes = [
  {
    path: '',
    component: AdminComponent,
    children: [
      { path: '', redirectTo: 'permissions', pathMatch: 'full' }, 
      { path: 'permissions', component: AdminPermissionsComponent },
      { path: 'enfants', component: AdminChildAssociationComponent },
    ],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class AdminRoutingModule { }
