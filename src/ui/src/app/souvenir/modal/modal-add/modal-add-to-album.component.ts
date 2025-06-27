// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit, ViewChild } from '@angular/core';
import { DocumentDto } from 'src/app/shared/models/document-dto';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { AlertComponent } from 'src/app/shared/component/alert/alert.component';
import { DocumentService } from 'src/app/shared/services/document.service';
import { SouvenirService } from '../../service/souvenir.service';

@Component({
  selector: 'app-modal-add-to-album',
  templateUrl: './modal-add-to-album.component.html',
  styleUrls: ['./modal-add-to-album.component.scss']
})
export class ModalAddSouvenirToAlbumComponent implements OnInit{
  onGoing  = false;
  souvenirs : DocumentDto[] = [];
  selectedSouvenirs: DocumentDto[] = [];
  album : DocumentDto;
  dataLoaded = false;
  constructor(private documentService: DocumentService,
    private activeModal: NgbActiveModal) {
  }
  
  ngOnInit() {

    this.documentService.getSouvenirsByAlbum(SouvenirService.ALL_SOUVENIRS_ALBUM).subscribe({
      next: (souvenirs) => this.souvenirsLoaded(souvenirs),
      error : (error) => this.souvenirsError(error)
    });
  }

  onSelection(event: { souvenir: DocumentDto, selected: boolean }) {
    if (event.selected) {
      if (!this.selectedSouvenirs.find(s => s.fileId === event.souvenir.fileId)) {
        this.selectedSouvenirs.push(event.souvenir);
      }
    } else {
      this.selectedSouvenirs = this.selectedSouvenirs.filter(s => s.fileId !== event.souvenir.fileId);
    }
  }

  addSouvenirs(){
    this.onGoing = true;
    const selectedSouvenirsPaths = this.selectedSouvenirs.map(s => s.path);
    this.documentService.moveSouvenirsToAlbum(selectedSouvenirsPaths, this.album.name).subscribe({
      next: () => {
        this.activeModal.close();
      },
      error: (error) => {
        console.error(error);
        throw new Error('Error while moving souvenirs to album');
      }
    });
  }

  souvenirsLoaded(souvenirs: DocumentDto[]): void {
    this.souvenirs = souvenirs;
    this.dataLoaded = true;
  }
  
  souvenirsError(error: any): void {
    console.error(error);
    throw new Error('Error while loadding souvenirs');
  }

  close() {
    this.activeModal.dismiss();
  }

  get atLeastOneSouvenir(): boolean {
    return this.souvenirs.length > 0;
  }

  get isSubmitDisabled(): boolean {
    return this.selectedSouvenirs.length === 0;
  }

}

