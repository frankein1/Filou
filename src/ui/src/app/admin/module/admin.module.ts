// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import {SharedModule} from "../../shared/shared.module";
import { AdminRoutingModule } from './admin-routing.module';
import { AdminPermissionsComponent } from '../component/permissions/admin-permissions.component';
import { AdminComponent } from '../admin.component';
import { AdminChildAssociationComponent } from '../component/child-association/child-association.component';

@NgModule({
    declarations: [
        AdminPermissionsComponent,
        AdminChildAssociationComponent,
        AdminComponent
    ],
    imports: [
        SharedModule,
        AdminRoutingModule
    ],
    providers: [
    ],
    exports: [
    ]
})
export class AdminModule { }
