// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID, NgModule } from '@angular/core';
import { SharedModule } from "../shared/shared.module";
import { DocumentComponent } from './component/document.component';
import { DocumentRoutingModule } from './document-routing.module';
import { PopupDocumentComponent } from './popup-import/popup-document.component';
import { FormsModule } from '@angular/forms';
import { PopupRenameDocComponent } from './popup-rename-doc/popup-rename-doc.component';
import {StorageInfosComponent} from "../shared/component/storage-infos/storage-infos.component";
import {LinkComponent} from "../shared/component/link/link.component";
registerLocaleData(localeFr);

@NgModule({
  declarations: [
    DocumentComponent,
    PopupDocumentComponent,
    PopupRenameDocComponent,
  ],
    imports: [
        SharedModule,
        DocumentRoutingModule,
        FormsModule,
        StorageInfosComponent
    ],
  providers: [
    { provide: LOCALE_ID, useValue: 'fr' }
  ]
})
export class DocumentModule { }
