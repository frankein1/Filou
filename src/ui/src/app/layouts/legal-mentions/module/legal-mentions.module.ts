// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { LegalMentionsRoutingModule } from './legal-mentions-routing.module';
import { LegalMentionsComponent } from '../legal-mentions.component';
import { SharedModule } from 'src/app/shared/shared.module';


@NgModule({
  declarations: [
    LegalMentionsComponent
  ],
  imports: [
    CommonModule,
    LegalMentionsRoutingModule,
    SharedModule
  ]
})
export class LegalMentionsModule { }
