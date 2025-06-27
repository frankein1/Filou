// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ValidationCguComponent } from '../validation-cgu.component';

const routes: Routes = [
  {
          path: '',
          pathMatch: 'full',
          component: ValidationCguComponent
      },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class ValidationCguRoutingModule { }
