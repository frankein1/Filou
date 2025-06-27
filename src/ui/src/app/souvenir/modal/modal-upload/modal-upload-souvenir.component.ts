// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit, ViewChild } from '@angular/core';
import { DocumentDto } from 'src/app/shared/models/document-dto';
import { DateUtils, UtilsService } from 'src/app/shared';
import { HttpEventType, HttpResponse } from '@angular/common/http';
import { FileUploadDto } from 'src/app/shared/models/file-upload-dto';
import { NgbActiveModal, NgbDateStruct } from '@ng-bootstrap/ng-bootstrap';
import { concatMap, iif, Observable, of } from 'rxjs';
import { AlertComponent } from 'src/app/shared/component/alert/alert.component';
import { DocumentService } from 'src/app/shared/services/document.service';
import { SouvenirService } from '../../service/souvenir.service';


@Component({
  selector: "app-add-souvenir",
  templateUrl: "./modal-upload-souvenir.component.html",
  styleUrls: ["./modal-upload-souvenir.component.scss"],
})
export class ModalUploadSouvenirComponent implements OnInit{
 
  allowedExtensions = ["jpg", "jpeg", "png"];

  @ViewChild(AlertComponent) alertComponent!: AlertComponent;
  files: FileUploadDto[] = [];
  documenTitle: string;
  uploadOngoing = false;
  formSubmited = false;
  albums: DocumentDto[];
  albumAllSouvenirs :DocumentDto;
  inputAlbum: DocumentDto;

  // Forms field
  albumName : string;
  dateSelected : NgbDateStruct | null = null;
  description : string;
  souvenirName : string;
  place : string;

  constructor(
    private documentService: DocumentService,
    private souvenirService : SouvenirService,
    private activeModal: NgbActiveModal
  ) {}

  ngOnInit() {
    this.souvenirService.albums$.subscribe(
      (albums : DocumentDto[]) => {
        this.albums = albums;
        this.albumAllSouvenirs = albums.filter(f => f.name === SouvenirService.ALL_SOUVENIRS_ALBUM)[0];
        if (this.inputAlbum) {
          this.albumName = this.inputAlbum.name;
        }
      }
    );
  }

  onDateSelection(date: NgbDateStruct | string) {
    if (DateUtils.isNgbDateStruct(date)) {
      this.dateSelected = date;
    } 
  }
  
  get albumsExceptAllAlbum() : DocumentDto[]{
    return this.albums.filter(f => f.name !== SouvenirService.ALL_SOUVENIRS_ALBUM);
  }

  onFilesUploaded(files: FileUploadDto[]) {
    if (!files || files.length == 0) {
      this.dateSelected = null;
    }
    this.files = files;
    for (let file of this.files) {
      if (!this.dateSelected && file.souvenirOriginalDate) {
        this.dateSelected = UtilsService.dateToNgbDateStruct(file.souvenirOriginalDate);
      }
    }
  }

  onFileError(error: string) {
    this.alertComponent.showAlert("warning", error);
  }

  uploadFiles() {
    const filesToUplad = this.files.filter((file) => !file.alreadyUploaded);
    this.prepareUpload(filesToUplad);
    if (filesToUplad.length == 0) {
      return;
    }
    this.uploadOngoing = true;
    const album = this.albums.filter(f => f.name === this.albumName)[0];
    filesToUplad.forEach((file) => {
      file.souvenirOriginalDate = UtilsService.toDate(this.dateSelected);
      file.souvenirDescription = this.description;
      file.souvenirPlace = this.place;
      this.documentService.uploadSouvenir(file, album.path).subscribe({
        next: (event) => {
          if (event.type === HttpEventType.UploadProgress) {
            var progress = Math.round((100 * event.loaded) / event.total);
            file.progress = progress;
          } else if (event instanceof HttpResponse) {
           this.uploadSuccess(file);
          }
        },
        error: (error: Error) => {
          this.uploadError(error, file);
        },
      });
    });
  }

  prepareUpload(filesToUplad: FileUploadDto[]) {
    if (!this.albumName || this.albumName === "") {
      this.albumName = this.albumAllSouvenirs.name;
    }
    for (let fileUploadDto of filesToUplad) {
      if (this.souvenirName && this.souvenirName !== "") {
        fileUploadDto.souvenirName = this.souvenirName;
      } else {
        fileUploadDto.souvenirName = fileUploadDto.content.name;
      }
    }
  }

  uploadError(error: Error, file: FileUploadDto) {
    this.alertComponent.showAlert("warning", error.message);
    this.uploadOngoing = false;
    file.progress = 0;
    file.error = true;
  }

  uploadSuccess(file: FileUploadDto) {
    file.progress = 100;
    file.success = true;
    file.alreadyUploaded = true;
    const filesToUplad = this.files.filter(
      (file) => !file.alreadyUploaded
    );
    if (filesToUplad.length == 0) {
      this.uploadOngoing = false;
      this.activeModal.close();
    }
  }

  get filesToUploadSize(): number {
    return this.files.filter((file) => !file.alreadyUploaded).length;
  }

  get isAllFilesUploaded(): boolean {
    return this.files.length > 0 && this.filesToUploadSize == 0;
  }

  close() {
    this.activeModal.dismiss();
  }
}

