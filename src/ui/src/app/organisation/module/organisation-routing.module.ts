// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { PopupSelectionComponent } from "../composant/popup-selection/popup-selection.component";
import { StructureGuard } from 'src/security/service/structure-guard.service';
import { MonStructureComponent } from '../composant/mon-structure/mon-structure.component';
import { MonServiceComponent } from '../composant/mon-service/mon-service.component';
import { OrganisationGuard } from 'src/security/service/organisation-guard.service';
import { PermissionGuard } from 'src/security/service/permission-guard.service';
import { MonServiceGuard } from 'src/security/service/mon-service-guard.service';
import { ListEncadrentsComponent } from '../composant/list-encadrents/list-encadrents.component';
import { ListEnfantsComponent } from '../composant/list-enfants/list-enfants.component';

const routes: Routes = [
    {
        path: '',
        pathMatch: 'full',
        canActivate: [PermissionGuard, OrganisationGuard],
        data: { permission: 'STRUCTURE' },
        component: PopupSelectionComponent
    },
    {
        path: 'selection',
        pathMatch: 'full',
        component: PopupSelectionComponent
    },
    {
        path: 'service',
        canActivate: [PermissionGuard, MonServiceGuard],
        data: { permission: 'STRUCTURE' },
        runGuardsAndResolvers: 'always',
        component: MonServiceComponent,
        children: [
            { path: 'list-assist-fami', component: ListEncadrentsComponent },
            { path: 'list-enfants', component: ListEnfantsComponent },
            { path: '', redirectTo: 'list-assist-fami', pathMatch: 'full' }
        ],
    },
    {
        path: 'structure',
        canActivate: [PermissionGuard, StructureGuard],
        runGuardsAndResolvers: 'always',
        data: { permission: 'STRUCTURE' },
        component: MonStructureComponent,
        children: [
            { path: 'list-encadrents', component: ListEncadrentsComponent },
            { path: 'list-enfants', component: ListEnfantsComponent },
            { path: '', redirectTo: 'list-encadrents', pathMatch: 'full' }
        ],
    },
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    exports: [RouterModule]
})
export class OrganisationRoutingModule { }
