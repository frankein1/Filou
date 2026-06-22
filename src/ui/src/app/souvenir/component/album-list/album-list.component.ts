// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, HostListener, OnInit, ViewChild} from '@angular/core';
import { NgbDropdown, NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { DocumentService } from 'src/app/shared/services/document.service';
import { DocumentDto, DocumentPermission } from 'src/app/shared/models/document-dto';
import { ToastService } from 'src/app/shared/services/toast.service';
import { SouvenirService } from '../../service/souvenir.service';
import { ProfileData } from 'src/app/profile/dto/profile.interface';
import { Observable } from 'rxjs';
import { ModalCreateRenameAlbumComponent } from '../../modal/modal-create-rename/modal-create-rename-album.component';
import { SouvenirComponent } from '../../souvenir.component';
import { Router } from '@angular/router';
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
  selector: "app-souvenir-album-list",
  templateUrl: "./album-list.component.html",
  styleUrl: "./album-list.component.scss",
})
export class AlbumListComponent implements OnInit {
  
  albums: DocumentDto[];
  profileData: ProfileData;
  error$: Observable<boolean>;
  rootSouvenirsAlbum: DocumentDto;

  @ViewChild('myDrop', { static: false }) myDrop!: NgbDropdown;

  constructor(
    private souvenirService: SouvenirService,
    private documentService: DocumentService,
    private ngbModal: NgbModal,
    private toastService: ToastService,
    private router: Router,
    private parent: SouvenirComponent,
    private navigationService: NavigationService
  ) {
  }

  ngOnInit() {
    this.parent.toggleHeaderMenu(true);
    this.souvenirService.albums$.subscribe((albums: DocumentDto[]) => {
      this.error$ = this.souvenirService.error$;
      if (albums) {
        this.rootSouvenirsAlbum = albums.filter(f => f.name === SouvenirService.ALL_SOUVENIRS_ALBUM)[0];
        this.albums  = albums.filter(f => f.name !== SouvenirService.ALL_SOUVENIRS_ALBUM);
        this.albums.forEach((album: DocumentDto) => {
          const firstSouvenir = this.firstSouvenir(album);
          if (firstSouvenir) {
            firstSouvenir.previewUrl = "assets/images/souvenirs/empty-album.svg";
            album.firstSouvenir = firstSouvenir;
          }
        });
      }
    });
    this.souvenirService.reloadAlbums().subscribe();
  }

  @HostListener('window:scroll', ['$event'])
    onScroll() {
      if (this.myDrop && this.myDrop.isOpen()) {
        this.myDrop.close();
      }
    }

  firstSouvenir(album: DocumentDto): DocumentDto {
    return album.documents && album.documents.length > 0 && album.documents[0];
  }

  downloadAlbum(event: MouseEvent, album: DocumentDto) {
    event.stopPropagation();
    this.souvenirService.download(album);
  }

  navigateToAlbum(event: MouseEvent, album: DocumentDto): void {
    event.preventDefault();
    this.navigationService.relativeNavigateTo(NavigationEnum.SOUVENIRS_ALBUM_DETAILS, {albumName: album.name});
  }

  imageLoaded(souvenir: DocumentDto) {
    if (souvenir) {
      this.documentService.loadPreview(souvenir);
    }
  }

  hasWritePermission(): boolean {
    return this.rootSouvenirsAlbum?.permissions.includes(DocumentPermission.WRITE)
      && this.souvenirService.hasWritePermissionOnSouvenirs();
  }

  hasDeletePermission(): boolean {
    return this.rootSouvenirsAlbum?.permissions.includes(DocumentPermission.DELETE)
      && this.souvenirService.hasDeletePermissionOnSouvenirs();
  }

  openDeleteAlbumModal(event: MouseEvent, album: DocumentDto){
    event.stopPropagation();
   this.souvenirService.openDeleteAlbumModal(album).subscribe();
  }

  openDropdown(event: MouseEvent) {
    event.stopPropagation();
  }

  isDisplayDropDown(album: DocumentDto): boolean {
    return this.hasDeletePermission() || album?.nbDocuments > 0;
  }

  openNewAlbumModal() {
    const activeModal = this.ngbModal.open(ModalCreateRenameAlbumComponent, {
      backdrop: 'static', 
      backdropClass: 'customBackdrop',  
      keyboard: false,
      centered: true,
    });
    activeModal.result.then(
      (fileName) => {
        this.toastService.show(`L'album ${fileName} a été créé.`, { classname: 'bg-success text-white', delay: 3000 });
        this.souvenirService.reloadAlbums().subscribe();
      }
    );
  }
}
