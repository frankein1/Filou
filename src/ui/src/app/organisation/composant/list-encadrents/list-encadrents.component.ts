// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { OrganisationService } from "../../service/organisation.service";
import { AuthentificationService, UtilsService } from "../../../shared";
import { PopupAddUpdateEducaComponent } from "../popup-add-update-educa/popup-add-update-educa.component";
import { NgbModal } from "@ng-bootstrap/ng-bootstrap";
import { SecurityService } from 'src/security/service/oauth-security.service';
import { User } from 'src/app/shared/models/user';
import { ModalDeleteConfirmation } from 'src/app/shared/modal/modal-delete/modal-delete-confirmation.component';
import { ToastService } from 'src/app/shared/services/toast.service';
import { DeleteEducatorModalComponent } from '../delete-educator-modal/delete-educator-modal.component';

@Component({
  selector: 'app-list-encadrents',
  templateUrl: './list-encadrents.component.html',
  styleUrl: './list-encadrents.component.scss'
})
export class ListEncadrentsComponent implements OnInit {
  structures: any[] = [];
  currentPage = 0;
  size = 10;
  sortColumn: string = 'startDate';
  sortDirection: string = 'desc'; // 'asc' ou 'desc'
  sort;
  searchValue: string | null = null; // Filtre
  totalPages: number;
  totalElements: number;
  firstElement: number;
  secondElement: number;
  user: User;
  paginatedData = [];
  filteredData = [];


  constructor(private organisationService: OrganisationService, private securityService: SecurityService,
    private modalService: NgbModal,
    private utilsService: UtilsService,
    private toastService: ToastService
  ) {
  }
  ngOnInit(): void {
    this.user = this.securityService.getConnectedUser();
    this.loadItems();
  }

  isConnectedUser(idUser: number): boolean {
    return this.user.idUser === idUser;
  }

  loadItems() {
    this.sort = `${this.sortColumn},${this.sortDirection}`;
    this.organisationService.getProfessionalStructures(this.currentPage, this.size, this.sort, this.searchValue)
      .subscribe((data) => {
        this.structures = data.content;
        this.totalElements = data.page.totalElements;
        this.totalPages = data.page.totalPages
        if (this.currentPage + 1 < this.totalPages) {
          this.firstElement = ((this.currentPage) * this.size) + 1;
          this.secondElement = (this.currentPage + 1) * this.size;
        } else if (this.currentPage + 1 === this.totalPages) {
          this.firstElement = ((this.currentPage) * this.size) + 1;
          this.secondElement = this.totalElements;
        }
      });
  }
  applyFilter(event: any) {
    const searchValue = event.target.value;
    this.searchValue = searchValue
    this.loadItems();
  }

  sortBy(column: string) {
    if (this.sortColumn === column) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortColumn = column;
      this.sortDirection = 'asc';
    }
    this.loadItems();
  }

  //Pagination

  paginateData() {
    const start = (this.currentPage - 1) * this.size;
    this.paginatedData = this.filteredData.slice(start, start + this.size);
  }

  prevPage(event: Event) {
    event.preventDefault();
    this.currentPage--;
    
    if (this.currentPage >= 0) {
      this.firstElement = ((this.currentPage - 1) * this.size) + 1;
      this.secondElement = this.currentPage * this.size;

      this.paginateData();
      this.loadItems()

    }
  }

  nextPage(event: Event) {
    event.preventDefault();
    this.currentPage++;

    if (this.currentPage < this.totalPages) {
      this.firstElement = ((this.currentPage - 1) * this.size) + 1;
      this.secondElement = this.currentPage * this.size;

      this.paginateData();
      this.loadItems()

    } else if (this.currentPage === this.totalPages) {

      this.firstElement = ((this.currentPage - 1) * this.size) + 1;
      this.secondElement = this.totalElements;
      this.paginateData();
      this.loadItems()

    }
  }

  getChildrenNames(item: any): string {
    if (item.children && item.children.length > 0) {
      return item.children
        .map(child => `${child.person.firstName} ${child.person.lastName.toUpperCase()}`)
        .join(', ');
    }
    return '-';
  }

  getProfessionalName(item: any): string {
    return `${item.professionalFirstName} ${item.professionalLastName.toUpperCase()}`

  }

  getPaginationRange(): (number | string)[] {
    const totalPagesToShow = 8;
    const range: (number | string)[] = [];

    if (this.totalPages <= totalPagesToShow) {
      return Array.from({ length: this.totalPages }, (_, i) => i + 1);
    }

    const showStart = this.currentPage <= 4;
    const showEnd = this.currentPage >= this.totalPages - 3;
    const showMiddle = !showStart && !showEnd;

    range.push(1, 2);

    if (showStart) {
      range.push(3, 4, 5, "...");
    } else if (showMiddle) {
      range.push("...", this.currentPage - 1, this.currentPage, this.currentPage + 1, "...");
    } else if (showEnd) {
      range.push("...", this.totalPages - 4, this.totalPages - 3, this.totalPages - 2);
    }

    range.push(this.totalPages - 1, this.totalPages);

    return range;
  }

  navigateToPage(page: number, event: Event) {
    event.preventDefault();

    this.currentPage = page - 1;
    this.loadItems();
  }

  private structureTypeMap = {
    SERVICE: {
      firstColonne: "Assistant familial",
      thirdColonne: "Ville",
      getValue: (item: any) => item.city || '-'
    },
    DEFAULT: {
      firstColonne: "Éducateurs",
      thirdColonne: "Groupe de vie",
      getValue: (item: any) => item.groupeVie || '-'
    }
  };

  getColumnName(position: 'firstColonne' | 'thirdColonne'): string {
    return this.structureTypeMap[this.user.structureType]?.[position] ||
      this.structureTypeMap.DEFAULT[position];
  }

  getDisplayedValue(item: any): string {
    return this.structureTypeMap[this.user.structureType]?.getValue(item) ||
      this.structureTypeMap.DEFAULT.getValue(item);
  }

  getSearchPlaceholder(): string {
    return this.user.structureType === "SERVICE"
      ? "Recherche un Assistant familial"
      : "Recherche un Éducateur";
  }
  getSortKey(): string {
    return this.user.structureType === 'SERVICE' ? 'p.city' : 'p.groupeVie';
  }

  modifierEncadrent(item: any) {
    const modalRef = this.modalService.open(PopupAddUpdateEducaComponent, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.educateurData = JSON.parse(JSON.stringify(item));

    modalRef.result.then((updatedData) => {
      if (updatedData) {
        this.loadItems();
      }
    }).catch(() => { });
  }

  deleteEducatorOrAssistant(proId: number, structId: number, proType: string){

    this.organisationService.deletePro(proId,structId).subscribe(() => {
      this.toastService.show(`L' "${proType}" a été supprimé.`, { classname: 'bg-success text-white', delay: 3000 });
      this.utilsService.hideSpinner();
      this.loadItems();
    }, error => {
      this.toastService.show(`L' "${proType}" n'a pas pu être supprimé.`, { classname: 'bg-warning text-white', delay: 3000 });
      this.utilsService.hideSpinner();
    });
  }

  deleteEncadrant(item: any){

    const modalRef = this.modalService.open(DeleteEducatorModalComponent, { size: 'lg', backdrop: 'static' })
    const proName = item.professionalFirstName + " " + item.professionalLastName;
    const proType = item.structureType === "STRUCTURE" ? "éducateur" : "assistant familial";
    modalRef.componentInstance.message = `Êtes-vous sûr de vouloir supprimer l'${proType} "${proName}" ?`;
    modalRef.componentInstance.warning = `L'${proType} "${proName}" ne sera plus rattaché à la stucture et ses liens avec les enfants seront supprimés.`;
    modalRef.componentInstance.proType = proType
    modalRef.componentInstance.children = this.getChildrenNames(item)
    
    modalRef.result.then(
      () => {
        this.utilsService.showSpinner();
        this.deleteEducatorOrAssistant(item.professionalId, item.structureId,proType);
      }
    );

  }
}