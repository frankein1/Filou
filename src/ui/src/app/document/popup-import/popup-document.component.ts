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
import { catchError, concatMap, EMPTY, iif, Observable, of } from 'rxjs';
import { AlertComponent } from 'src/app/shared/component/alert/alert.component';

@Component({
  selector: 'app-popup-document',
  templateUrl: './popup-document.component.html',
  styleUrls: ['./popup-document.component.scss']
})
export class PopupDocumentComponent {

  @ViewChild(AlertComponent) alertComponent!: AlertComponent;
  document: DocumentDto;
  files: FileUploadDto[] = [];
  expectedDocument: boolean;
  documentPath: string;
  originalDocument: DocumentDto;
  documenTitle: string;
  uploadOngoing = false;
  documentName: string;
  replaceDocument: boolean;
  formSubmited = false;

  allowedExtensions = ["jpg", "jpeg", "png","pdf"];

  constructor(private documentService: DocumentService,
    private activeModal: NgbActiveModal) {
  }

  setDocument(document: DocumentDto, replaceDocument: boolean) {
    this.document = document;
    this.documenTitle = document.name;
    this.replaceDocument = replaceDocument;
    if (this.document.documents && !replaceDocument) {
      for (const doc of this.document.documents) {
        const fileUpload = new FileUploadDto(doc.name, true);
        fileUpload.success = true;
        this.files.push(fileUpload);
      }
    }
  }

  computeFolderPath(files: FileUploadDto[]) {
    this.formSubmited = true;
    if (this.expectedDocument) {
      //expected document => the folder name is the one sent by the backend ("..../Administratif/Acte de naissance")
      this.documentPath = this.document.folder;
      this.documentName = this.document.name;
    } else if (files.length == 1) {
      //Unexpected document with one file => the folder name is the name of the root folder ("..../Administratif")
      this.documentPath = this.document.folder;
      const file = files[0];
      file.content = this.documentService.cloneFileChangeName(file.content, this.documentName);
    } else {
      //Unexpected document with many files => the folder name is the name typed in the popup ("..../Administratif/Passeport bis")
      this.documentPath = this.document.folder + "/" + this.documentName;
    }
  }

  getPopupTitle(){
    let title : string;
    if (this.replaceDocument) {
      title = "Remplacer";
    } else {
      title = "Importer";
    }
    if (this.documenTitle) {
      title += " le document (" + this.documenTitle + ")";
    } else {
      title += " un document";
    }
    return title;
  }

  uploadFiles() {
    this.computeFolderPath(this.files);
    this.formSubmited = true;
    if (!this.documentName || this.documentName.length < 3) {
      return;
    }
    const filesToUplad = this.files.filter(file => !file.alreadyUploaded);
    if (filesToUplad.length == 0) {
      return;
    }
    this.uploadOngoing = true;
    this.deleteExistingDocument().pipe(
      concatMap(() => this.documentService.createFolders(this.documentPath)),
      catchError((error: Error) => {
        this.alertComponent.showAlert("warning", "Erreur pendant le téléchargement du fichier");
        this.uploadOngoing = false;
        return EMPTY;
      })
    ).subscribe(() => {
      filesToUplad.forEach(file => {
        this.documentService.uploadDocument(file, this.documentPath).subscribe({
          next: event => {
            if (event.type === HttpEventType.UploadProgress) {
              var progress = Math.round(100 * event.loaded / event.total);
              file.progress = progress;
            } else if (event instanceof HttpResponse) {
              file.progress = 100;
              file.success = true;
              file.alreadyUploaded = true;
              const filesToUplad = this.files.filter(file => !file.alreadyUploaded);
              if (filesToUplad.length == 0) {
                this.uploadOngoing = false;
                this.activeModal.close(this.documentName);
                return;
              }
            }
          },
          error: (error : Error) => {
            this.alertComponent.showAlert("warning", "Erreur pendant le téléchargement du fichier");
            this.uploadOngoing = false;
            file.progress = 0;
            file.error = true;
            return;
          }
        })
      })
    });
  }

  deleteExistingDocument(): Observable<Object> {
    if (this.originalDocument && this.originalDocument.documents?.length > 0) {
      return this.documentService.deleteFolderContent(this.originalDocument.path);
    } else {
      return of(null);
    }
  }

  get filesToUploadSize() : number{
    return this.files.filter(file => !file.alreadyUploaded).length;
  }

  get isAllFilesUploaded() : boolean{
    return this.files.length > 0 && this.filesToUploadSize == 0;
  }

  close() {
    this.activeModal.dismiss();
  }

  removeFileExtension(filename) {
    return filename.substring(0, filename.lastIndexOf('.')) || filename;
  }

  onFileError(error: string) {
    this.alertComponent.showAlert("warning", error);
  }


  onFilesUploaded(files: FileUploadDto[]) {
    if (!this.expectedDocument && this.files.length == 0) {
      if (files.length > 1) {
        this.documentName = this.removeFileExtension(files[0].name);
      } else {
        this.documentName = files[0].name;
      }
    }
    this.files = files;
  }
}

