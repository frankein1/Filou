// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { SharedModule } from 'src/app/shared/shared.module';
import {NotificationRoutingModule} from "./notification-rounting.module";
import {NotificationComponent} from "./component/notification.component";


@NgModule({
  declarations: [
      NotificationComponent
    ],
    imports: [
        SharedModule,
        NotificationRoutingModule
    ]
})
export class NotificationModule { }

