// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';

import { HomeComponent } from '../accueil/home.component';
import { HomeDocumentsComponent } from './components/home-documents/home-documents.component';
import { SharedModule } from '../shared/shared.module';
import { HomeEventComponent } from './components/home-event/home-event.component';
import { HomeSouvenirsComponent } from './components/home-souvenirs/home-souvenirs.component';

@NgModule({
  declarations: [
    HomeComponent,
    HomeDocumentsComponent,
    HomeSouvenirsComponent,
    HomeEventComponent
  ],
  imports: [
    SharedModule
  ]
})
export class HomeModule { }
