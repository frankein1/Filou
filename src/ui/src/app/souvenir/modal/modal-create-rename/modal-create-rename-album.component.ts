// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ViewChild } from '@angular/core';
import { DocumentDto } from 'src/app/shared/models/document-dto';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { AlertComponent } from 'src/app/shared/component/alert/alert.component';
import { DocumentService } from 'src/app/shared/services/document.service';

@Component({
  selector: 'app-modal-create-rename-album',
  templateUrl: './modal-create-rename-album.component.html',
  styleUrls: ['./modal-create-rename-album.component.scss']
})
export class ModalCreateRenameAlBumComponent {

  static FORBIDDEN_CHARACTERS = ["/", "<", ">", ":", "\"", "\\", "|", "?", "*", "%"];

  @ViewChild(AlertComponent) alertComponent!: AlertComponent;
  onGoing  = false;
  originalAlbum : DocumentDto;
  newAlbumName : string;
  isCreation = true;

  constructor(private documentService: DocumentService,
    private activeModal: NgbActiveModal) {
  }
 
  createOrRenameAlbum(){
    if (!this.isNameValid()){
      return;
    }
    this.onGoing = true;
    if (this.isCreation) {
      this.createAlbum();
    } else {
      this.renameAlbum();
    }
  }

  setOriginalAlbum(originalAlbum: DocumentDto) {
    this.originalAlbum = originalAlbum;
    this.newAlbumName = originalAlbum.name;
    this.isCreation = false;
  }

  renameAlbum() {
    this.documentService.rename(this.originalAlbum.path, this.newAlbumName).subscribe({
      next: () => this.activeModal.close(this.newAlbumName),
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

  createAlbum() {
    this.documentService.createAlbumSouvenir(this.newAlbumName).subscribe({
      next: () => this.activeModal.close(this.newAlbumName),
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
  
  get isButtonDisabled() : boolean {
    return this.onGoing || !this.newAlbumName || this.newAlbumName.length === 0 
      || (!this.isCreation && this.originalAlbum && this.newAlbumName === this.originalAlbum.name);
  }

  isNameValid() : boolean{
    if (!this.isCreation && this.newAlbumName === this.originalAlbum?.name) {
      this.alertComponent.showAlert("warning", "Le nom de l'album doit différent du précédent");
      return false;
    }
    if (!this.newAlbumName || this.newAlbumName.length == 0) {
      this.alertComponent.showAlert("warning", "Le nom de l'album ne doit pas être vide");
      return false;
    }
    if (this.newAlbumName.length > 100) {
      this.alertComponent.showAlert("warning", "Le nom de l'album ne doit pas faire plus de 100 caractères");
      return false;
    }
    for (const forbiddenChar of ModalCreateRenameAlBumComponent.FORBIDDEN_CHARACTERS) {
      if (this.newAlbumName.includes(forbiddenChar)) {
        this.alertComponent.showAlert("warning", "Le nom de l'album ne doit pas contenir " +
           " de caractères non autorisés : " + ModalCreateRenameAlBumComponent.FORBIDDEN_CHARACTERS.join(' '));
        return false;
      }
    }
    return true;
  }
  
  close() {
    this.activeModal.dismiss();
  }
}

