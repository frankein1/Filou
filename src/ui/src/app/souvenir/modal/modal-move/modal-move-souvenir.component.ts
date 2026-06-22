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
import {TagColor, TagSize} from "../../../shared/constants/tag.enum";

@Component({
  selector: 'app-modal-move-souvenir',
  templateUrl: './modal-move-souvenir.component.html',
  styleUrls: ['./modal-move-souvenir.component.scss']
})
export class ModalMoveSouvenir implements OnInit{

  @ViewChild(AlertComponent) alertComponent!: AlertComponent;
  onGoing  = false;
  souvenir : DocumentDto;
  title : string;
  albums: DocumentDto[];
  selectedAlbum : DocumentDto;
  originalAlbum : DocumentDto;

  constructor(private documentService: DocumentService,
    private souvenirService: SouvenirService,
    private activeModal: NgbActiveModal) {
  }
 
  ngOnInit() {
    this.souvenirService.albums$.subscribe((albums: DocumentDto[]) => {
      if (albums) {
        albums.forEach(a => {
          if (a.name === this.souvenir.folder) {
            this.originalAlbum = a;
            this.selectAlbum(a);
          }
        });
        this.albums  = albums.filter(f => f.name !== SouvenirService.ALL_SOUVENIRS_ALBUM);
      }
    });
  }
  get currentFolderName(){
    if(this.souvenir){
      if (this.souvenir.folder === SouvenirService.ALL_SOUVENIRS_ALBUM) {
        return "Tous mes souvenirs";
      }
      return this.souvenir.folder ;
    }
    return "";
  }

  selectAlbum(album : DocumentDto) {
    this.selectedAlbum = album;
  }

  get isChangeValid()  : boolean{
    if (!this.originalAlbum || !this.selectedAlbum) {
      return false;
    }
    return this.originalAlbum?.fileId !== this.selectedAlbum?.fileId;
  }

  isAlbumSelected(album){
    return album === this.selectedAlbum;
  }

  onKeyup(event: KeyboardEvent, album: DocumentDto) {
    if (event.key === 'Tab') {
      this.selectAlbum(album);
    }
  }

  moveSouvenir(){
    if (!this.isChangeValid){
      return;
    }
    this.onGoing = true;
    this.documentService.move(this.souvenir, this.selectedAlbum).subscribe({
      next: () => this.activeModal.close(this.selectedAlbum.name),
      error: (err) => {
        this.onGoing = false;
        if (err.message.includes('Conflict')) {
          this.alertComponent.showAlert("warning", "Un album existe déjà avec ce nom");
        } else {
          this.alertComponent.showAlert("warning", "Impossible de créer l'album");
        }
      }
    });
  }
  
  close() {
    this.activeModal.dismiss();
  }

  protected readonly TagColor = TagColor;
  protected readonly TagSize = TagSize;
}

