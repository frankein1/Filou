// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { PermissionComponent } from './permission.component';

@NgModule({
  declarations: [
    PermissionComponent,
  ],
  imports: [
    SharedModule
  ]
})
export class PermissionModule { }
