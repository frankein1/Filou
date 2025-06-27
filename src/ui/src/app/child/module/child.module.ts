// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { LOCALE_ID,NgModule } from '@angular/core';
import { registerLocaleData, CommonModule } from '@angular/common';
import { ChildRoutingModule } from '../module/child-routing.module';
import localeFr from '@angular/common/locales/fr';
import { ChildComponent } from '../component/child.component';
import { SharedModule } from "../../shared/shared.module";
import { CreateUserModalComponent } from '../component/popup/create-user-modal/create-user-modal.component';
import { ReactiveFormsModule } from '@angular/forms';

registerLocaleData(localeFr);

@NgModule({
  declarations: [
    ChildComponent,
    CreateUserModalComponent
   ],
  imports: [
    CommonModule,
    SharedModule,
    ChildRoutingModule,
    ReactiveFormsModule
    
  ],
  providers: [
    { provide: LOCALE_ID, useValue: 'fr' }
  ]
})
export class ChildModule { }
