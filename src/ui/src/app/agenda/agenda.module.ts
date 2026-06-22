// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { FullCalendarModule } from '@fullcalendar/angular';
import { SharedModule } from 'src/app/shared/shared.module';
import { ListAgendaEventsComponent } from './component/list-agenda-events/list-agenda-events.component';
import { Routes } from '@angular/router';
import { AgendaRoutingModule } from './agenda-rounting.module';
import { EventDetailsModalComponent } from './component/event-details-modal-component/event-details-modal-component';
import { EventCardComponent } from './component/list-agenda-events-mobile/event-card-component/event-card.component';
import { ListAgendaEventsMobileComponent } from './component/list-agenda-events-mobile/list-agenda-events-mobile.component';
import { EventEditionModalComponent } from './component/event-edition-modal-component/event-edition-modal-component';
import { ReccuringEventDatePickerComponent } from './component/event-edition-modal-component/reccuring-event-date-picker/reccuring-event-date-picker.component';

const routes: Routes = [
  { path: '', component: ListAgendaEventsComponent },  // correspond à '/list-form'
]

@NgModule({
    declarations: [
        ListAgendaEventsComponent,
        EventDetailsModalComponent,
        EventEditionModalComponent,
        EventCardComponent,
        ListAgendaEventsMobileComponent,
        ReccuringEventDatePickerComponent
    ],
    exports: [
        EventCardComponent
    ],
    imports: [
        FullCalendarModule,
        SharedModule,
        AgendaRoutingModule,
    ]
})
export class AgendaModule { }

