// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit} from '@angular/core';
import {NgbModal} from '@ng-bootstrap/ng-bootstrap';
import {DocumentService} from 'src/app/shared/services/document.service';
import {UtilsService} from 'src/app/shared';
import {DocumentDto, DocumentPermission} from 'src/app/shared/models/document-dto';
import {ToastService} from 'src/app/shared/services/toast.service';
import {SouvenirService} from '../../service/souvenir.service';
import {Observable} from 'rxjs';
import {ProfileData} from 'src/app/profile/dto/profile.interface';
import {ActivatedRoute} from '@angular/router';
import {SouvenirComponent} from '../../souvenir.component';
import {ModalCreateRenameAlbumComponent} from '../../modal/modal-create-rename/modal-create-rename-album.component';
import {ModalAddSouvenirToAlbumComponent} from '../../modal/modal-add/modal-add-to-album.component';
import {ModalSelectAddUploadComponent} from '../../modal/modal-select-add-upload/modal-select-add-upload.component';
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
  selector: "app-album-detail",
  templateUrl: "./album-detail.component.html",
  styleUrl: "./album-detail.component.scss",
})
export class AlbumDetailComponent implements OnInit {
  error$: Observable<boolean>;
  souvenirs: DocumentDto[];
  profileData: ProfileData;
  albumName: string;
  album: DocumentDto;
  albumAllSouvenirs: DocumentDto;

  constructor(
    private documentService: DocumentService,
    private ngbModal: NgbModal,
    private souvenirService: SouvenirService,
    private utilsService: UtilsService,
    private toastService: ToastService,
    private parent: SouvenirComponent,
    private route: ActivatedRoute,
    private navigationService: NavigationService
  ) {} 

  ngOnInit() {
    this.parent.toggleHeaderMenu(false);
    this.error$ = this.souvenirService.error$;
    this.loadCurrentAlbum();
    this.loadSouvenirs();
  }

  loadCurrentAlbum() {
    //TODO: ADPAT WITH NAVIGATION SERVICE
    this.route.queryParams.subscribe(params => {
      this.albumName = params['albumName'];
    });
    this.albumName = this.navigationService.getQueryParams('albumName');
    if (this.albumName === SouvenirService.ALL_SOUVENIRS_ALBUM) {
      this.navigationService.relativeNavigateTo(NavigationEnum.SOUVENIRS_LIST);
    }
    this.souvenirService.albums$.subscribe((albums: DocumentDto[]) => {
      this.error$ = this.souvenirService.error$;
      if(albums){
        this.album  = albums.filter(f => f.name === this.albumName)[0];
        if (!this.album) {
          this.navigationService.relativeNavigateTo(NavigationEnum.SOUVENIRS);
        }
        this.albumAllSouvenirs = albums.filter(f => f.name === SouvenirService.ALL_SOUVENIRS_ALBUM)[0];
      } 
    });
  }

  loadSouvenirs() {
    if (this.albumName) {
      this.utilsService.showSpinner();
      this.documentService.getSouvenirsByAlbum(this.albumName).subscribe({
        next: (souvenirs) => this.souvenirsLoaded(souvenirs),
        error : (error) => this.souvenirsError(error)
      });
    }
  }

  isAlreadyInAlbum(souvenir : DocumentDto) : boolean{
    return souvenir.folder !== SouvenirService.ALL_SOUVENIRS_ALBUM;
  }

  souvenirsError(error: any): void {
      console.error(error);
      this.souvenirService.setError(true);
      this.utilsService.hideSpinner();
  }

  imageLoaded(souvenir: DocumentDto) {
    this.documentService.loadPreview(souvenir);
  }

  hasDeletePermission(): boolean {
    return this.album?.permissions.includes(DocumentPermission.DELETE)
      && this.souvenirService.hasDeletePermissionOnSouvenirs();
  }

  hasWritePermission(): boolean {
    return this.album?.permissions.includes(DocumentPermission.WRITE)
      && this.souvenirService.hasWritePermissionOnSouvenirs();
  }

  souvenirsLoaded(souvenirs: DocumentDto[]) {
    this.souvenirs = souvenirs;
    this.utilsService.hideSpinner();
  }

  get isAlbumEmpty() : boolean {
    return this.souvenirs && this.souvenirs.length === 0;
  }

  openDeleteAlbumModal(album: DocumentDto){
    this.souvenirService.openDeleteAlbumModal(album).subscribe({
      next: () => {
        this.navigationService.relativeNavigateTo(NavigationEnum.SOUVENIRS);
      }
    });
  }
   
  downloadAlbum(album: DocumentDto) {
    this.souvenirService.download(album);
  }

  openSelectAddUploadModal() {
    const activeModal = this.ngbModal.open(ModalSelectAddUploadComponent, {
      backdrop: 'static', backdropClass: 'customBackdrop',  centered: true
    });
    activeModal.componentInstance.albumAllSouvenirs = this.albumAllSouvenirs;
    activeModal.result.then((selection) => {
      if (selection === 'upload') {
        this.openUploadSouvenirPopup();
      } else {
        this.openAddSouvenirPopup();
      }
    });
  }

  openUploadSouvenirPopup() {
    const activeModal = this.souvenirService.buildUploadPopup();
    activeModal.componentInstance.inputAlbum = this.album;
    activeModal.result.then(() => {
      this.toastService.show(`Le souvenir a bien été importé.`, {
        classname: "bg-success text-white",
        delay: 3000,
      });
      this.souvenirService.reloadAlbums().subscribe();
      this.loadSouvenirs();
    });
  }
  
  openAddSouvenirPopup() {
    const activeModal = this.ngbModal.open(ModalAddSouvenirToAlbumComponent, {
      backdrop: 'static', backdropClass: 'customBackdrop',  centered: true, size: "lg"
      , windowClass: 'modal-with-scroll'
    });
    activeModal.componentInstance.album = this.album;
    activeModal.result.then(() => {
      this.souvenirService.reloadAlbums().subscribe();
      this.loadSouvenirs();
    });
  }

  downloadSouvenir(souvenir: DocumentDto) {
    this.souvenirService.download(souvenir);
  }

  onClickSouvenir(event: { souvenir: DocumentDto, selected: boolean }) {
    this.souvenirService.goToSouvenirDetail(event.souvenir);
  }

  openRenameAlbumModal(album : DocumentDto) {
    const activeModal = this.ngbModal.open(ModalCreateRenameAlbumComponent, {
      backdrop: 'static', backdropClass: 'customBackdrop',  centered: true,
    });
    activeModal.componentInstance.setOriginalAlbum(album);
    activeModal.result.then(
      (newAlbumName) => {
        this.albumName = newAlbumName;
        this.toastService.show(`L'album ${album.name} a été renommé.`, { classname: 'bg-success text-white', delay: 3000 });
        this.souvenirService.reloadAlbums().subscribe({
          next: () => {
            this.navigationService.relativeNavigateTo(NavigationEnum.SOUVENIRS_ALBUM_DETAILS, {newAlbumName: this.albumName});
          }
        });
      }
    );
  }

  protected readonly NavigationEnum = NavigationEnum;
}
