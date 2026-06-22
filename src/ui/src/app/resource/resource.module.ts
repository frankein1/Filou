// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ResourceComponent } from './resource.component';

@NgModule({
  declarations: [
    ResourceComponent,
  ],
  imports: [
    SharedModule
  ]
})
export class ResourceModule { }
