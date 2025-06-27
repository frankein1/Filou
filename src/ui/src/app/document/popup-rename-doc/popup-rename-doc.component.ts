// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ViewChild } from '@angular/core';
import { DocumentService } from '../../shared/services/document.service';
import { DocumentDto } from 'src/app/shared/models/document-dto';
import { UtilsService } from 'src/app/shared';
import { HttpEventType, HttpResponse } from '@angular/common/http';
import { FileUploadDto } from 'src/app/shared/models/file-upload-dto';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { concatMap, iif, Observable, of } from 'rxjs';
import { AlertComponent } from 'src/app/shared/component/alert/alert.component';

@Component({
  selector: 'app-popup-rename-doc',
  templateUrl: './popup-rename-doc.component.html',
  styleUrls: ['./popup-rename-doc.component.scss']
})
export class PopupRenameDocComponent {

  static FORBIDDEN_CHARACTERS = ["/", "<", ">", ":", "\"", "\\", "|", "?", "*"];

  @ViewChild(AlertComponent) alertComponent!: AlertComponent;
  document: DocumentDto;
  renameOnGoing  = false;
  newName : string;

  constructor(private documentService: DocumentService,
    private activeModal: NgbActiveModal) {
  }
 
  setDocument(document: DocumentDto){
    this.document = document;
    this.newName = document.name;
  }

  renameDocument(){
    if (!this.isNameValid()){
      return;
    }
    this.renameOnGoing = true;
    this.documentService.rename(this.document.path, this.newName).subscribe(() => {
      this.activeModal.close();
    });
  }

  get submitDisabled() : boolean{
    return this.renameOnGoing || this.newName === this.document.name;
  }

  isNameValid() : boolean{
    if (this.newName === this.document.name){
      this.alertComponent.showAlert("warning", "Le nom du document n'a pas été modifié");
      return false;
    }
    if (!this.newName || this.newName.length == 0) {
      this.alertComponent.showAlert("warning", "Le nom du document ne doit pas être vide");
      return false;
    }
    if (this.newName.length > 100) {
      this.alertComponent.showAlert("warning", "Le nom du document ne doit pas faire plus de 100 caractères");
      return false;
    }
    for (const forbiddenChar of PopupRenameDocComponent.FORBIDDEN_CHARACTERS) {
      if (this.newName.includes(forbiddenChar)) {
        this.alertComponent.showAlert("warning", "Le nom du document ne doit pas contenir " +
           " de caractères non autorisés : " + PopupRenameDocComponent.FORBIDDEN_CHARACTERS.join(' '));
        return false;
      }
    }
    return true;
  }
  
  close() {
    this.activeModal.dismiss();
  }
}

