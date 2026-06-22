// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {AfterViewInit, Component, HostListener, OnInit, ViewChild} from '@angular/core';
import {DocumentService} from '../../shared/services/document.service';
import { DocumentDto, DocumentPermission} from 'src/app/shared/models/document-dto';
import {AuthentificationService, UtilsService} from 'src/app/shared';
import {NgbModal, NgbModalRef} from '@ng-bootstrap/ng-bootstrap';
import {PopupDocumentComponent} from '../popup-import/popup-document.component';
import {ToastService} from 'src/app/shared/services/toast.service';
import {format} from 'date-fns';
import {PopupRenameDocComponent} from '../popup-rename-doc/popup-rename-doc.component';
import {StorageInfosComponent} from "../../shared/component/storage-infos/storage-infos.component";
import {LinkSize, LinkVariant} from "../../shared/constants/link.enum";
import { ModalDeleteConfirmation } from 'src/app/shared/modal/modal-delete/modal-delete-confirmation.component';

@Component({
  selector: 'app-document',
  templateUrl: './document.component.html',
  styleUrls: ['./document.component.scss']
})
export class DocumentComponent implements OnInit {
  @ViewChild(StorageInfosComponent) storageInfosComponent?: StorageInfosComponent;
  loadingStorageInfos = true;


  static DISPLAYABLE_CONTENT_TYPES = ["application/pdf", "image/png", "image/jpeg", "image/jpg"];
  documents: DocumentDto[];
  filterText: string;
  error = false;
  mapFolderCardIconName = new Map<string, string>([
    ['Administratif', 'card-other'],
    ['ASE', 'card-health'],
    ['Santé', 'card-education'],
    ['Scolarité', 'card-ase'],
    ['Autres', 'card-administration'],
    ['Documents juridiques', 'card-administration']
  ]);

  selectedSection: string = 'Administratif';

  filteredCategories: DocumentDto[] = [];

  constructor(private documentService: DocumentService,
    private ngbModal: NgbModal,
    private authentificationService: AuthentificationService,
    private utilsService: UtilsService,
    private toastService: ToastService) {
  }

  ngOnInit() {
    this.reloadDocuments();
  }

  reloadDocuments() {
    this.utilsService.showSpinner();
    this.documentService.getDocumentsByCategory().subscribe({
      next : documents => {
          this.documents = documents;
          this.error = false;
          this.utilsService.hideSpinner();
          this.findAndFilterCategories();
      },
      error : e => {
        console.error(e);
        this.error = true;
        this.utilsService.hideSpinner();
      }
    });
  }

  scrollLock: boolean = false;

  @HostListener('window:scroll', [])
    onScroll(): void {
    //limit the scroll event to avoid performance issues
    if( this.scrollLock) {return;}
    else{
        this.scrollLock = true;
        setTimeout(() => {
            this.scrollLock = false;
        }, 10);
    }

      const sections = [
        { id: 'Administratif', offsetTop: document.getElementById('container_Administratif')?.offsetTop || 0,
          offSetBottom: document.getElementById('container_Administratif')?.offsetTop + document.getElementById('container_Administratif')?.offsetHeight || 0 },
        { id: 'ASE', offsetTop: document.getElementById('container_ASE')?.offsetTop || 0,
          offSetBottom: document.getElementById('container_ASE')?.offsetTop + document.getElementById('container_ASE')?.offsetHeight || 0 },
        { id: 'Documents juridiques', offsetTop: document.getElementById('container_Documents juridiques')?.offsetTop || 0,
          offSetBottom: document.getElementById('container_Documents juridiques')?.offsetTop + document.getElementById('container_Documents juridiques')?.offsetHeight || 0 },
        { id: 'Santé', offsetTop: document.getElementById('container_Santé')?.offsetTop || 0,
          offSetBottom: document.getElementById('container_Santé')?.offsetTop + document.getElementById('container_ASE')?.offsetHeight || 0 },
        { id: 'Scolarité', offsetTop: document.getElementById('container_Scolarité')?.offsetTop || 0,
          offSetBottom: document.getElementById('container_Scolarité')?.offsetTop + document.getElementById('container_Scolarité')?.offsetHeight || 0 },
        { id: 'Autres', offsetTop: document.getElementById('container_Autres')?.offsetTop || 0,
          offSetBottom: document.getElementById('container_Autres')?.offsetTop + document.getElementById('container_Autres')?.offsetHeight || 0 }
      ];
  
      const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
      const maxScrollPosition = document.documentElement.scrollHeight - window.innerHeight;
      if (currentScrollPosition >= maxScrollPosition) {
        this.selectedSection = 'Autres';
      } else {
        for (let i = sections.length - 1; i >= 0; i--) {
          if (currentScrollPosition >= sections[i].offsetTop - 500 && currentScrollPosition < sections[i].offSetBottom - 500) {
            this.selectedSection = sections[i].id;
            break;
          }
        }
      }
    }

  diplayAllDocuments(document: DocumentDto) {
    document.displayAll = true;
  }

  diplayFewDocuments(document: DocumentDto) {
    document.displayAll = false;
  }
  
  docCategoriesOrder: string[] = null;

  findAndFilterCategories(): void {
    let documentsCategories = this.documents;
    if (documentsCategories) {
      if (this.filterText) {
        const categoriesWithFiltersDocs = [];
        for (const folderDoc of documentsCategories) {
          const folderDocCopy = { ...folderDoc };
          folderDocCopy.documents = folderDoc.documents.filter(document => {
            return document.name.toLowerCase().includes(this.filterText.toLowerCase())
          });
          categoriesWithFiltersDocs.push(folderDocCopy);
        }
        documentsCategories = categoriesWithFiltersDocs;
      }
      for (const d of documentsCategories) {
        d.documents.sort((d1, d2) => d1.name.localeCompare(d2.name));
      }
      const finalListToReturn = documentsCategories.filter(doc => this.isReadable(doc) && this.hasCategoryViewPermission(doc));

      //the header will be displayed only if the user has the permission to view the category
      this.docCategoriesOrder = finalListToReturn.map(doc => doc.name);
      this.filteredCategories = finalListToReturn ;
    }
  }

  getCategoryId(category : string){
    return category.replace(" ", "-");
  }

  listPermittedDocuments(rootDocument: DocumentDto): DocumentDto[] {
    //Display a document because : 
    if (this.isWriteable(rootDocument)) {
      // - The user has write permissions so he can see all documents of folder, even the empty ones
      return rootDocument.documents;
    } else {
      // - The documents that are not empty because the user has read permissions
      return rootDocument.documents?.filter(doc => !this.isDocumentEmpty(doc));
    }
  }

  listDisplayableDocuments(rootDocument: DocumentDto): DocumentDto[] {
    let docs = this.listPermittedDocuments(rootDocument);
    if (rootDocument.displayAll) {
      return docs;
    } else {
      return docs.slice(0, 4);
    }
  }

  downloadDocument(document: DocumentDto) {
    this.documentService.downloadBig(document.path);
    this.toastService.show(`Le téléchargement du document "${document.name}" va commencer.`, {
      classname: 'bg-success text-white',
      delay: 5000});
  }

  displayDocument(document: DocumentDto) {
    this.utilsService.showSpinner();
    this.documentService.download(document.path).subscribe({
      next: response => { 
        this.utilsService.hideSpinner();
        const url = window.URL.createObjectURL(response.body);
        window.open(url, '_blank');
      },
      error: e => { 
        this.utilsService.hideSpinner();
        this.toastService.show(`Une erreur est survenue lors du téléchargement`, {
          classname: 'bg-danger text-white',
          delay: 3000
        });
      }
    });
  }
  
  isDocumentDisplayable(document: DocumentDto): boolean {
    if (!document.is_directory) {
      return DocumentComponent.DISPLAYABLE_CONTENT_TYPES.includes(document.contentType);
    } else if (document.documents.length == 1) {
      return DocumentComponent.DISPLAYABLE_CONTENT_TYPES.includes(document.documents[0].contentType);
    }
    return false;
  }

  openDeleteConfirmation(doc: DocumentDto)  {
    const activeModal = this.ngbModal.open(ModalDeleteConfirmation, {
      backdrop: 'static', 
      backdropClass: 'customBackdrop', 
       centered: true,
    });
    activeModal.componentInstance.message = `Êtes-vous sûr de vouloir supprimer le document "${doc.name}" ?`;
    activeModal.result.then(() => {
      this.deleteFolder(doc);
    })
  }

  deleteFolder(document: DocumentDto): void {
    this.utilsService.showSpinner();
    if (document.expected) {
      this.documentService.deleteFolderContent(document.path).subscribe(() => {
        this.onDeleteSuccess(document);
        this.reloadDocuments();
      });
    } else {
      this.documentService.deleteFolderSkipNotExists(document.path).subscribe(() => {
        this.onDeleteSuccess(document);
        this.reloadDocuments();
      });
    }

  }
  
  onDeleteSuccess(document: DocumentDto) {
    this.toastService.show(`Le document "${document.name}" a bien été supprimé.`, { classname: 'bg-success text-white', delay: 3000 });
  }

  buildUploadPopup(): NgbModalRef {
    return this.ngbModal.open(PopupDocumentComponent, {
      backdrop: 'static',
      backdropClass: 'customBackdrop',
      size: 'lg',
      centered: true
    });
  }

  openUploadPopupEmptyDoc(document: DocumentDto) {
    const activeModal = this.buildUploadPopup();
    activeModal.componentInstance.expectedDocument = false;
    const newDoc = new DocumentDto();
    newDoc.path = document.path;
    newDoc.folder = document.folder;
    activeModal.componentInstance.setDocument(newDoc, false);
    activeModal.result.then(
      (fileName) => {
        this.onDownloadSuccess(fileName);
      }
    );
  }

  openUploadPopup(document: DocumentDto, replaceDocument = false) {
    const activeModal = this.buildUploadPopup();
    activeModal.componentInstance.expectedDocument = document.expected;
    activeModal.componentInstance.originalDocument = document;
    activeModal.componentInstance.setDocument(document, replaceDocument);
    activeModal.result.then(
      (fileName) => {
        this.onDownloadSuccess(fileName);
      }
    );
  }

  onDownloadSuccess(fileName: string) {
    this.toastService.show(`Le document "${fileName}" a bien été téléchargé.`, { classname: 'bg-success text-white', delay: 3000 });
    this.reloadDocuments();
  }

  openRenamePopup(document: DocumentDto) {
    const activeModal = this.ngbModal.open(PopupRenameDocComponent, {
      backdrop: 'static',
      backdropClass: 'customBackdrop',
      size: 'xl',
      centered: true
    });
    activeModal.componentInstance.setDocument(document);
    activeModal.result.then(
      (fileName) => {
        this.toastService.show(`Le document a bien été renommé.`, { classname: 'bg-success text-white', delay: 3000 });
        this.reloadDocuments();
      }
    );
  }

  formatDate(date: Date) {
    return format(date, 'dd/MM/yyyy');
  }

  isUpdateable(document: DocumentDto): boolean {
    return this.isDeletable(document) && this.isWriteable(document);
  }

  isReadable(document: DocumentDto): boolean {
    return document.permissions != null && document.permissions.includes(DocumentPermission.READ);
  }

  isWriteable(document: DocumentDto): boolean {
    return document.permissions != null && document.permissions.includes(DocumentPermission.WRITE);
  }

  isDeletable(document: DocumentDto): boolean {
    return document.permissions != null && document.permissions.includes(DocumentPermission.DELETE);
  }

  public hasCategoryDeletePermission(document : DocumentDto): boolean {
    return this.authentificationService.userHasPermission("DOC_" + document.categoryCode + "_DELETE");
  }

  public hasCategoryEditPermission(document : DocumentDto): boolean {
    return this.authentificationService.userHasPermission("DOC_" + document.categoryCode + "_EDIT");
  }

  public hasCategoryViewPermission(document : DocumentDto): boolean {
    return this.authentificationService.userHasPermission("DOC_" + document.categoryCode + "_VIEW");
  }

  public hasPermissionCategory(category : string): boolean {
    return this.authentificationService.userHasPermission("DOC_" + category + "_VIEW");
  }

  countDocs(document: DocumentDto): number {
    return document.documents.filter(d => {
      if (d.is_directory) {
        return d.documents != null && d.documents.length > 0;
      } else {
        //If document with single file, nothing in documents attribute
        return true;
      }
    }).length;
  }

  iconCardName(folderName : string){
    return this.mapFolderCardIconName.get(folderName);
  }

  isDocumentEmpty(folder : DocumentDto){
    return folder.documents.length === 0 && folder.is_directory;
  }

  scrollTo(elementId : string){
    this.selectedSection = elementId;
    const headerDiv = document.getElementById("main-header");
    const targetDiv = document.getElementById(elementId);
    const targetPosition = targetDiv.offsetTop - headerDiv.offsetHeight; 
    window.scrollTo({
      top: targetPosition, 
      behavior: "smooth" 
    });
  }

    protected readonly LinkVariant = LinkVariant;
  protected readonly LinkSize = LinkSize;
}
