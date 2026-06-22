// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID, NgModule } from '@angular/core';
import {SharedModule} from "../../shared/shared.module";
import {SouvenirComponent} from "../souvenir.component";
import { SouvenirRoutingModule } from './souvenir-routing.module';
import { ModalUploadSouvenirComponent } from '../modal/modal-upload/modal-upload-souvenir.component';
import { ModalCreateRenameAlbumComponent } from '../modal/modal-create-rename/modal-create-rename-album.component';
import { ModalDeleteConfirmation } from '../../shared/modal/modal-delete/modal-delete-confirmation.component';
import { ModalMoveSouvenir } from '../modal/modal-move/modal-move-souvenir.component';
import { AlbumDetailComponent } from '../component/album-details/album-detail.component';
import { AlbumListComponent } from '../component/album-list/album-list.component';
import { SouvenirListComponent } from '../component/souvenir-list/souvenir-list.component';
import { SouvenirDetailComponent } from '../component/souvenir-detail/souvenir-detail.component';
import { SouvenirPreviewComponent } from '../component/souvenir-preview/souvenir-preview.component';
import { ModalAddSouvenirToAlbumComponent } from '../modal/modal-add/modal-add-to-album.component';
import { ModalSelectAddUploadComponent } from '../modal/modal-select-add-upload/modal-select-add-upload.component';
import {StorageInfosComponent} from "../../shared/component/storage-infos/storage-infos.component";
import {TagComponent} from "../../shared/component/tag/tag.component";
registerLocaleData(localeFr);

@NgModule({
    declarations: [
        ModalCreateRenameAlbumComponent,
        ModalDeleteConfirmation,
        ModalMoveSouvenir,
        ModalUploadSouvenirComponent,
        ModalAddSouvenirToAlbumComponent,
        ModalSelectAddUploadComponent,
        SouvenirComponent,
        AlbumDetailComponent,
        AlbumListComponent,
        SouvenirListComponent,
        SouvenirDetailComponent,
        SouvenirPreviewComponent
    ],
    imports: [
        SharedModule,
        SouvenirRoutingModule,
        StorageInfosComponent
    ],
    providers: [
        { provide: LOCALE_ID, useValue: 'fr' }
    ]
})
export class SouvenirModule { }