// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, EventEmitter, HostListener, Input, OnInit, Output, ViewChild} from '@angular/core';
import { NgbDropdown, NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { DocumentDto, DocumentPermission } from 'src/app/shared/models/document-dto';
import { ToastService } from 'src/app/shared/services/toast.service';
import { SouvenirService } from '../../service/souvenir.service';
import { ModalMoveSouvenir } from '../../modal/modal-move/modal-move-souvenir.component';
import { DocumentService } from '../../../shared/services/document.service';

@Component({
  selector: "app-souvenir-preview",
  templateUrl: "./souvenir-preview.component.html",
  styleUrl: "./souvenir-preview.component.scss",
})
export class SouvenirPreviewComponent implements OnInit {

  @Input() souvenir: DocumentDto;
  @Input() actionButton : boolean = false;
  @Input() selectionButton : boolean = false;

  @Output() dataChanged: EventEmitter<void> = new EventEmitter<void>();
  @Output() onSelection = new EventEmitter<{ souvenir: DocumentDto, selected: boolean }>();
  isSelected: boolean = false;

  @ViewChild('myDrop', { static: false }) myDrop!: NgbDropdown;

  constructor(
    private ngbModal: NgbModal,
    private documentService: DocumentService,
    private souvenirService: SouvenirService,
    private toastService: ToastService) {}

  ngOnInit() {
    this.souvenir.previewUrl = "assets/images/souvenirs/empty-album.svg";
  }

  @HostListener('window:scroll', ['$event'])
  onScroll() {
    if (this.myDrop && this.myDrop.isOpen()) {
      this.myDrop.close();
    }
  }

  onClick() {
    if (this.selectionButton) {
      this.isSelected = !this.isSelected;
    } 
    this.onSelection.emit({ souvenir: this.souvenir, selected: this.isSelected });
  }

  openDropdown(event: MouseEvent) {
    event.stopPropagation();
  }

  imageLoaded(souvenir: DocumentDto) {
    this.documentService.loadPreview(souvenir);
  }

  isAlreadyInAlbum(souvenir : DocumentDto) : boolean{
    return souvenir.folder !== SouvenirService.ALL_SOUVENIRS_ALBUM;
  }

  downloadSouvenir(event: MouseEvent, souvenir: DocumentDto) {
    event.stopPropagation();
    this.souvenirService.download(souvenir);
  }

  openDeleteSouvenirModal(event: MouseEvent, souvenir: DocumentDto){
    event.stopPropagation();
    this.souvenirService.openDeleteSouvenirModal(souvenir).subscribe({
      next: () => {
        this.dataChanged.emit();
      }
    });
  }

  hasWritePermission(): boolean {
    return this.souvenir?.permissions.includes(DocumentPermission.WRITE)
      && this.souvenirService.hasWritePermissionOnSouvenirs();
  }
  
  hasDeletePermission(): boolean {
      return this.souvenir?.permissions.includes(DocumentPermission.DELETE)
        && this.souvenirService.hasDeletePermissionOnSouvenirs();
  }

  openMoveSouvenirModal(event: MouseEvent, souvenir: DocumentDto) {
    event.stopPropagation();
    const activeModal = this.ngbModal.open(ModalMoveSouvenir, {
      backdrop: 'static', backdropClass: 'customBackdrop',  centered: true, size: "xl"
    });
    activeModal.componentInstance.title = "Ajouter à un album";
    activeModal.componentInstance.souvenir = souvenir;
    activeModal.result.then(
      (folder) => {
        this.toastService.show(`Le souvenir "${souvenir.name}" a été déplacé dans l'album : ${folder}.`,
               { classname: 'bg-success text-white', delay: 3000 });
        this.souvenirService.reloadAlbums().subscribe();
        this.dataChanged.emit();
      }
    );
  }
  
}
