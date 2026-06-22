// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from "@angular/core";
import { RouterModule, Routes } from "@angular/router";
import { StructureComponent } from "../structure.component";
import { StructureProfessionalsComponent } from "../components/list-professionals/structure-professionals.component";

const routes: Routes = [
  {
    path: "",
    component: StructureComponent,
    children: [
      { path: "", redirectTo: "professionels", pathMatch: "full" },
      { path: "professionels", component: StructureProfessionalsComponent },
    ],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class OrganisationRoutingModule {}
