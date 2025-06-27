// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from "@angular/core";
import { BehaviorSubject, catchError, finalize, Observable, tap, throwError} from "rxjs";
import { DocumentDto } from "src/app/shared/models/document-dto";
import { DocumentService } from "src/app/shared/services/document.service";
import { ToastService } from "src/app/shared/services/toast.service";
import { AuthentificationService, UtilsService } from "src/app/shared";
import * as fileSaver from 'file-saver';
import { NgbDateStruct, NgbModal, NgbModalRef } from "@ng-bootstrap/ng-bootstrap";
import { ModalUploadSouvenirComponent } from "../modal/modal-upload/modal-upload-souvenir.component";
import { ModalDeleteConfirmation } from "../../shared/modal/modal-delete/modal-delete-confirmation.component";
import { Router } from "@angular/router";
import { SecurityService } from '../../../security/service/oauth-security.service';
import { UserService } from '../../shared/services/userService';
import {NavigationEnum} from "../../shared/constants/navigation.enum";
import {NavigationService} from "../../shared/services/navigation.service";


@Injectable({
  providedIn: "root",
})
export class SouvenirService  {
 
  static ALL_SOUVENIRS_ALBUM = "Tous";
  private errorSubject: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(
    false
  );
  error$: Observable<boolean> = this.errorSubject.asObservable();

  private albumsSubject = new BehaviorSubject<DocumentDto[]>(null);
  albums$ = this.albumsSubject.asObservable();

  constructor(
    private documentService: DocumentService,
    private utilsService: UtilsService,
    private toastService: ToastService,
    private ngbModal: NgbModal,
    private authentificationService: AuthentificationService,
    private navigationService: NavigationService
  ) {}

  setError(hasError: boolean): void {
    this.errorSubject.next(hasError);
  }

  reloadAlbums() : Observable<DocumentDto[]> {
    this.utilsService.showSpinner();
    return this.documentService.getAlbumsSouvenir().pipe(
      tap((albums) => {
        // Actions internes
        this.albumsSubject.next(albums);
        this.setError(false);
      }),
      catchError((error) => {
        this.setError(true);
        return throwError(() => error); 
      }),
      finalize(() => {
        this.utilsService.hideSpinner();
      })
    );
  }

  download(document: DocumentDto) {
    this.documentService.downloadBig(document.path);
    this.toastService.show(`Le téléchargement de "${document.name}" va commencé.`, {
      classname: 'bg-success text-white',
      delay: 5000});
  }

  buildDownloadFileName(document: DocumentDto) {
    return document.is_directory ? document.name + ".zip" : document.name;
  }

  buildUploadPopup(): NgbModalRef {
    return this.ngbModal.open(ModalUploadSouvenirComponent, {
      backdrop: "static",
      backdropClass: "customBackdrop",
      size: "xl",
      centered: true
    });
  }

  onUploadSuccess(fileName: string) {
    this.toastService.show(`Le document "${fileName}" a bien été importé.`, {
      classname: "bg-success text-white",
      delay: 3000,
    });
  }

  openDeleteSouvenirModal(souvenir: DocumentDto) : Observable<void> {
    const activeModal = this.ngbModal.open(ModalDeleteConfirmation, {
      backdrop: 'static', backdropClass: 'customBackdrop',  centered: true,
    });
    activeModal.componentInstance.message = "Êtes-vous sûr de vouloir supprimer ce souvenir ?";
    return new Observable<void>((observer) => { 
        activeModal.result.then(() => {
          this.utilsService.showSpinner();
          this.documentService.deleteFile(souvenir.path).subscribe({
            next : () => {
              this.toastService.show(`Le souvenir "${souvenir.name}" a été supprimé.`, { classname: 'bg-success text-white', delay: 3000 });
              observer.next();
              observer.complete();
            },
            error : () => {
              this.toastService.show(`Le souvenir "${souvenir.name}" n'a pas pu être supprimé.`, { classname: 'bg-warning text-white', delay: 3000 });
              this.utilsService.hideSpinner();
              observer.error(new Error("Erreur lors de la suppression du fichier."));
            }
          });
        }
      ).catch(() => {
        observer.complete();
      });
    });
  }

  openDeleteAlbumModal(album: DocumentDto) : Observable<void>{
    const activeModal = this.ngbModal.open(ModalDeleteConfirmation, {
      backdrop: 'static', backdropClass: 'customBackdrop',  centered: true,
    });
    activeModal.componentInstance.message = `Êtes-vous sûr de vouloir supprimer l'album "${album.name}" ?`;

    return new Observable<void>((observer) => {
      activeModal.result.then(
        () => {
          this.utilsService.showSpinner();
          this.documentService.deleteFolderSkipNotExists(album.path).subscribe({
            next : () => {
              this.toastService.show(`L'album "${album.name}" a été supprimé.`, { classname: 'bg-success text-white', delay: 3000 });
              return this.reloadAlbums().subscribe({
                next: () => {
                  observer.next();
                  observer.complete();
                }
              });
            },
            error : () => {
              this.toastService.show(`L'album "${album.name}" n'a pas pu être supprimé.`, { classname: 'bg-warning text-white', delay: 3000 });
              this.utilsService.hideSpinner();
              observer.error(new Error("Erreur lors de la suppression du fichier."));
            }
          });
        }
      ).catch(() => {
        observer.complete();
      });
    });
  }
 
  goToSouvenirDetail(souvenir: DocumentDto) {
    this.navigationService.relativeNavigateTo(NavigationEnum.SOUVENIRS_DETAILS, {
      albumName: souvenir.folder,
      souvenirName: souvenir.name
    });
  }

  hasWritePermissionOnSouvenirs(): boolean {
    return this.authentificationService.userHasPermission("SOUVENIR_EDIT");
  }

  hasReadPermissionOnSouvenirs(): boolean {
    return this.authentificationService.userHasPermission("SOUVENIR_READ");
  }

  hasDeletePermissionOnSouvenirs(): boolean {
    return this.authentificationService.userHasPermission("SOUVENIR_DELETE");
  }
}
