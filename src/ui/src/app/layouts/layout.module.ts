// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import {
  FooterComponent,
  MainComponent
} from '.';
import { PhoneFormatPipe } from '../shared/phone-format-pipe/phone-format.pipe';
import { SharedModule } from '../shared/shared.module';
import { LeftMenuComponent } from './left-menu/left-menu.component';
import {LinkComponent} from "../shared/component/link/link.component";

@NgModule({
  declarations: [
    MainComponent,
    FooterComponent,
    LeftMenuComponent,
    PhoneFormatPipe,
  ],
    imports: [
        SharedModule
    ],
  exports: [
    PhoneFormatPipe
  ]
})
export class LayoutModule { }
