// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import { NgbDateStruct, NgbModal, NgbModalRef } from '@ng-bootstrap/ng-bootstrap';
import { DocumentService } from 'src/app/shared/services/document.service';
import { DateUtils, UtilsService } from 'src/app/shared';
import { DocumentDto, DocumentPermission } from 'src/app/shared/models/document-dto';
import { ToastService } from 'src/app/shared/services/toast.service';
import { SouvenirService } from '../../service/souvenir.service';
import {  Observable} from 'rxjs';
import {ActivatedRoute, Params, Router} from '@angular/router';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { parseISO } from 'date-fns';
import { FileUploadComponent } from 'src/app/shared/component/file-upload/file-upload.component';
import { FileUploadDto } from 'src/app/shared/models/file-upload-dto';
import { HttpResponse } from '@angular/common/http';
import { co } from '@fullcalendar/core/internal-common';
import { th } from 'date-fns/locale';
import { SouvenirComponent } from '../../souvenir.component';
import { DateValidator } from 'src/app/shared/validators/date-validator';
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
  selector: "app-souvenir-detail",
  templateUrl: "./souvenir-detail.component.html",
  styleUrl: "./souvenir-detail.component.scss",
})
export class SouvenirDetailComponent implements OnInit {

  error$: Observable<boolean>;
  errorSave = false;

  albumName: string;
  souvenirName: string;
  souvenirSrcUrl : string
  souvenir: DocumentDto;
  isModification = false;
  form: FormGroup;
  dateSelected : NgbDateStruct | null = null;
  @ViewChild(FileUploadComponent) fileUpload!: FileUploadComponent;
  
  constructor(
    private documentService: DocumentService,
    private souvenirService: SouvenirService,
    private utilsService: UtilsService,
    private toastService: ToastService,
    private route: ActivatedRoute,
    private navigationService: NavigationService,
    private parent: SouvenirComponent,
    private fb: FormBuilder
  ) {}

  ngOnInit() {
    this.parent.toggleHeaderMenu(false);
    this.utilsService.showSpinner();
    this.error$ = this.souvenirService.error$;
    this.route.queryParams.subscribe(params => {
      this.albumName = params['albumName'];
      this.souvenirName = params['souvenirName'];
      this.loadSouvenirContent();
      this.loadSouvenirData();
    });
  }
  
  get souvenirFullName() {
    return this.souvenir.souvenirAuthorFirstName && this.souvenir.souvenirAuthorFamilyName &&
    this.souvenir.souvenirAuthorFirstName + " " + this.souvenir.souvenirAuthorFamilyName;
  }
  
  loadSouvenirData(hideSpinner = false) {
    this.documentService
    .getSouvenirInfo(this.albumName, this.souvenirName)
    .subscribe({
      next: (souvenir : DocumentDto) => {
        this.souvenir = souvenir;
        if (hideSpinner) {
          this.utilsService.hideSpinner();
        }
      },
      error: (error) => {
        console.error("Error while loading souvenir data " + this.albumName + "/" + this.souvenirName, error);
      },
    });
  }

  loadSouvenirContent() {
    this.documentService
    .getSouvenirContent(this.albumName, this.souvenirName)
    .subscribe({
      next: (blobPreview) => {
        this.souvenirSrcUrl = URL.createObjectURL(blobPreview);
        this.utilsService.hideSpinner();
      },
      error: (error) => {
        this.utilsService.hideSpinner();
        console.error(
          "Error while loading souvenir content " + this.albumName + "/" + this.souvenirName,
          error
        );
      },
    });
  }

  openUploadDiag() {
    this.fileUpload.openUploadDialog();
  }

  hasWritePermission(): boolean {
    return this.souvenir?.permissions.includes(DocumentPermission.WRITE)
      && this.souvenirService.hasWritePermissionOnSouvenirs();
  }

  hasDeletePermission(): boolean {
    return this.souvenir?.permissions.includes(DocumentPermission.DELETE)
      && this.souvenirService.hasDeletePermissionOnSouvenirs();
  }

  fileSelected(file : File){
    this.utilsService.showSpinner();
    const fileUploadDto = new FileUploadDto(file.name, false);
    fileUploadDto.souvenirOriginalDate = parseISO(this.souvenir.souvenirDate);
    fileUploadDto.souvenirDescription = this.souvenir.souvenirDescription;
    fileUploadDto.souvenirPlace = this.souvenir.souvenirPlace;
    fileUploadDto.souvenirName = this.souvenir.souvenirName;
    fileUploadDto.content = this.documentService.cloneFileChangeName(file, this.souvenir.name);
    this.documentService.uploadSouvenir(fileUploadDto, this.souvenir.folderPath).subscribe({
      next: (event) => {
        if (event instanceof HttpResponse) {
          this.loadSouvenirContent();
          this.toastService.show("Le fichier a été remplacé", { classname: 'bg-success text-white', delay: 3000 });
        }
      },
      error: (error: Error) => {
        console.error("Error while uploading file", error);
        this.toastService.show("Le fichier n'a pas pu être remplacé", { classname: 'bg-danger text-white', delay: 3000 });
      },
    });
  }

  get souvenirDate() : Date{
    return this.form.get('date').value as Date;
  }

  submitChanges() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.utilsService.showSpinner();
    const souvenirToUpdate  : DocumentDto = {
      ... this.souvenir,
      souvenirName: this.form.get('name').value,
      souvenirDescription: this.form.get('description').value || null,
      souvenirDate: this.souvenirDate.toISOString(),
      souvenirPlace: this.form.get('place').value || null,
    }

    this.documentService.updateSouvenirInfo(souvenirToUpdate).subscribe({
      next : () => {
        this.toastService.show("Les modifications ont été enregistrées", { classname: 'bg-success text-white', delay: 3000 });
        this.isModification = false;
        this.loadSouvenirData(true);
      },
      error: (error) => {
        this.errorSave = true;
        console.error("Error while saving souvenir data " + this.albumName + "/" + this.souvenirName, error);
        this.utilsService.hideSpinner();
      }
    });
  }

  displayModification() {
    this.errorSave = false;
    this.isModification = true;
    let dateSouvenir = null;
    if (this.souvenir.souvenirDate) {
      dateSouvenir = parseISO(this.souvenir.souvenirDate);
      this.dateSelected  = {
        year: dateSouvenir.getFullYear(),
        month: dateSouvenir.getMonth() + 1,
        day: dateSouvenir.getDate()
      };
    }
    this.form = this.fb.group({
      name: [this.souvenir?.souvenirName, [Validators.required, Validators.maxLength(50)]],
      description: [this.souvenir?.souvenirDescription, [Validators.maxLength(500)]],
      date: [dateSouvenir, [Validators.required]],
      place: [this.souvenir?.souvenirPlace, [Validators.maxLength(100)]]
    });
  }

  onDateSelection(date: NgbDateStruct | string) {
    if (DateUtils.isNgbDateStruct(date)) {
      this.form.get('date').setValue(DateUtils.toDate(date));
    } else {
      this.form.get('date').setValue(null);
    }
  }
  
  cancelModification() {  
    this.isModification = false;
  }
  
  downloadSouvenir() {
    this.souvenirService.download(this.souvenir);
  }
 
  openDeleteModal(){
    this.souvenirService.openDeleteSouvenirModal(this.souvenir).subscribe({
      next: () => {
        this.navigationService.relativeNavigateTo(NavigationEnum.SOUVENIRS_ALBUM_DETAILS, {albumName: this.albumName});
      }
    });
  }

  relativeNavigateTo(path: NavigationEnum, params: Params = {}): Promise<boolean> {
    return this.navigationService.relativeNavigateTo(path, {queryParams: params});
  }

  absoluteNavigateTo(path: NavigationEnum): Promise<boolean> {
    return this.navigationService.absoluteNavigateTo(path);
  }



  protected readonly NavigationService = NavigationService;
  protected readonly NavigationEnum = NavigationEnum;
}
