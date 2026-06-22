// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { StructureService } from "../../service/structure.service";
import { PopupProfessionalsComponent } from "../modal-professional/popup-professionals.component";
import { NgbModal } from "@ng-bootstrap/ng-bootstrap";
import { SecurityService } from 'src/security/service/oauth-security.service';
import { Child, User, UserProfile } from 'src/app/shared/models/user';
import { ToastService } from 'src/app/shared/services/toast.service';
import { DeleteProfessionalModalComponent } from '../modal-delete-professional/modal-delete-professional.component';
import { UtilsService } from 'src/app/shared/services/utils.service';
import { Structure } from 'src/app/shared/models/structure-dto';
import { ProfessionalStructureDto } from 'src/app/admin/service/professional-structure-dto';
import { ModalCreateUpdateStructureComponent } from '../modal-unit/modal-create-rename-structure.component';
import { StructureTypeEnum } from 'src/app/shared/models/enums/structure-type.enum';
import { ModalDeleteConfirmation } from 'src/app/shared/modal/modal-delete/modal-delete-confirmation.component';

@Component({
  selector: 'app-structure-professionals',
  templateUrl: './structure-professionals.component.html',
  styleUrl: './structure-professionals.component.scss'
})
export class StructureProfessionalsComponent implements OnInit {
  professionals: ProfessionalStructureDto[] = [];
  currentPage = 0;
  size = 10;
  sortColumn: string = 'startDate';
  sortDirection: string = 'desc';
  sort;
  searchValue: string | null = null;
  totalPages: number;
  totalElements: number;
  firstElement: number;
  secondElement: number;
  user: User;
  paginatedData = [];
  filteredData = [];
  selectedStructure?: Structure;
  selectedUnit?: Structure;
  structures? : Structure[];
  units? : Structure[];
  childrenList : Child[];
  unitChildrenList : Child[];
  loaded = false;

  constructor(private structureService: StructureService, private securityService: SecurityService,
    private modalService: NgbModal,
    private utilsService: UtilsService,
    private toastService: ToastService,
    private ngbModal: NgbModal
  ) {
  }
  ngOnInit(): void {
    this.user = this.securityService.getConnectedUser();
    this.loadStructureList();
  }


  isConnectedUser(idUser: number): boolean {
    return this.user.idUser === idUser;
  }

  isDisplayCityInfo(pro : ProfessionalStructureDto): boolean {
    return pro.profileCode === UserProfile.FamilyAssistant;
  }
  
  canProBeDeleted(pro : ProfessionalStructureDto){
    if (this.isConnectedUser(pro.userId) || pro.sourceDepartment) {
      return false;
    }
    return true;
  }

  isStructureUnit(): boolean {
    return this.selectedStructure && this.selectedStructure.type == StructureTypeEnum.STRUCTURE_UNIT;
  }

  loadStructureList(structure?: Structure) {
      this.structureService.getStructureList().subscribe((structures : Structure[]) => {
        this.utilsService.hideSpinner();
        this.structures = structures.filter(s => 
          s.type == StructureTypeEnum.STRUCTURE || s.type == StructureTypeEnum.STRUCTURE_UNIT
        );
       
        if (this.structures && this.structures.length > 0) {
          if (structure) {
            this.selectedStructure = this.structures.find(s => s.id === structure.parentStructureId);
          } else {
            this.selectedStructure = this.structures[0];
          }
          this.structureChanged(structure);
        }
        this.loadProfessionals();
        this.loaded = true;
      });
    }

  get structureName(){
    var name = "";
    if (this.selectedStructure) {
        name = this.selectedStructure.name;
    }
    if (this.selectedStructure?.type !== StructureTypeEnum.STRUCTURE_UNIT && this.selectedUnit) {
      if (name.length > 0) {
        name += " - ";
      }
      name += this.selectedUnit.name;
    } 
    return name;
  }

  structureChanged(unit?: Structure){
    this.selectedUnit = null;
    this.professionals = [];
    
    if (this.selectedStructure.type == StructureTypeEnum.STRUCTURE_UNIT) {
        this.units = [this.selectedStructure];
    } else {
        this.units = this.selectedStructure.unitList;
    }
    
    if (this.units && this.units.length > 0) {
      if (unit) {
        this.selectedUnit = this.units.find(u => u.id === unit.id);
      } else {
        this.selectedUnit = this.units[0];
      }
    }
    this.loadProfessionals();
    this.loadStructureChildren();
  }

  loadStructureChildren() {
    var structureId : number;
    if (this.selectedStructure) {
      structureId = this.selectedStructure.id;
    } else if (this.selectedUnit && this.selectedUnit.parentStructureId) {
      structureId = this.selectedUnit.parentStructureId;
    } else {
      return;
    }
    this.structureService.getChildOfStructure(structureId).subscribe(childrenList => {
        this.childrenList = childrenList;
        this.childrenList.forEach(c => c.name = c.person.firstAndLastName);
    });
    if (this.selectedUnit) {
        this.structureService.getChildOfStructure(this.selectedUnit.id).subscribe(childrenList => {
          this.unitChildrenList = childrenList;
          this.unitChildrenList.forEach(c => c.name = c.person.firstAndLastName);
        });
    }
  }

  isAllowedToModifyStructure(){
    return !this.isStructureUnit() && this.selectedStructure && this.selectedStructure.manageRight;
  }

  isAllowedToModifyUnit() {
    return !this.isStructureUnit() && this.isUnitAdmin() && this.selectedStructure;
  }

  isUnitAdmin(){
      return this.selectedUnit && this.selectedUnit.manageRight;
  }

  isUnit(){
      return this.selectedUnit?.type == StructureTypeEnum.UNIT;
  }

  loadProfessionals() {
    this.sort = `${this.sortColumn},${this.sortDirection}`;
    if (this.selectedUnit) {
      this.structureService.getProfessionalsOfStructure(this.currentPage, this.size, this.selectedUnit, this.sort, this.searchValue)
      .subscribe((data) => {
        this.professionals = data.content;
        this.totalElements = data.totalElements;
        this.totalPages = data.totalPages
        if (this.currentPage + 1 < this.totalPages) {
          this.firstElement = ((this.currentPage) * this.size) + 1;
          this.secondElement = (this.currentPage + 1) * this.size;
        } else if (this.currentPage + 1 === this.totalPages) {
          this.firstElement = ((this.currentPage) * this.size) + 1;
          this.secondElement = this.totalElements;
        }
      });
    }
  }

  applyFilter(event: any) {
    const searchValue = event.target.value;
    this.searchValue = searchValue
    this.loadProfessionals();
  }

  sortBy(column: string) {
    if (this.sortColumn === column) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortColumn = column;
      this.sortDirection = 'asc';
    }
    this.loadProfessionals();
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
      this.loadProfessionals()

    }
  }

  nextPage(event: Event) {
    event.preventDefault();
    this.currentPage++;

    if (this.currentPage < this.totalPages) {
      this.firstElement = ((this.currentPage - 1) * this.size) + 1;
      this.secondElement = this.currentPage * this.size;

      this.paginateData();
      this.loadProfessionals()

    } else if (this.currentPage === this.totalPages) {

      this.firstElement = ((this.currentPage - 1) * this.size) + 1;
      this.secondElement = this.totalElements;
      this.paginateData();
      this.loadProfessionals()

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
    this.loadProfessionals();
  }


  openAddProfessionalModal(){
    const modalRef = this.modalService.open(PopupProfessionalsComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.structure = this.selectedUnit;
    modalRef.componentInstance.children = [...this.unitChildrenList];
    modalRef.result.then(
        (updatedData) => {
          this.loadProfessionals();
        },
        (reason) => {}
    );
  }

  openAddStructureUnitModal(create : boolean) {
      const modalRef = this.ngbModal.open(ModalCreateUpdateStructureComponent, {
         size: 'lg', backdrop: 'static', backdropClass: 'customBackdrop',  centered: true,
      });
      modalRef.componentInstance.structure = this.selectedStructure;
      modalRef.componentInstance.childrenList = [...this.childrenList];
      if (create) {
        modalRef.componentInstance.isCreation = true;
      } else {
        modalRef.componentInstance.setOriginalStructure(this.selectedUnit);
      }
      modalRef.result.then(
        (structure : Structure) => {
          this.toastService.show(`Action effectuée avec succès.`, { classname: 'bg-success text-white', delay: 3000 });
          this.loadStructureList(structure);
        }
      );
    }


  updateProfessional(item: ProfessionalStructureDto) {
    const modalRef = this.modalService.open(PopupProfessionalsComponent, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.professionalData = JSON.parse(JSON.stringify(item));
    modalRef.componentInstance.structure = this.selectedUnit;
    modalRef.componentInstance.children = [...this.unitChildrenList];
    modalRef.result.then((updatedData) => {
      if (updatedData) {
        this.loadProfessionals();
      }
    }).catch(() => { });
  }

  deleteProfessional(proId: number, structId: number){
    this.structureService.deletePro(proId,structId).subscribe(() => {
      this.toastService.show(`Le professionnel a été supprimé.`, { classname: 'bg-success text-white', delay: 3000 });
      this.utilsService.hideSpinner();
      this.loadProfessionals();
    }, error => {
      this.toastService.show(`Le professionnel n'a pas pu être supprimé.`, { classname: 'bg-warning text-white', delay: 3000 });
      this.utilsService.hideSpinner();
    });
  }

  openDeleteProModal(item: ProfessionalStructureDto){
    const modalRef = this.modalService.open(DeleteProfessionalModalComponent, { size: 'lg', backdrop: 'static' })
    modalRef.componentInstance.children = this.getChildrenNames(item)
    modalRef.componentInstance.professional = item;
    modalRef.result.then(
      () => {
        this.utilsService.showSpinner();
        this.deleteProfessional(item.professionalId, item.structureId);
      }
    );
  }

  openDeleteUnitModal()  {
    const activeModal = this.ngbModal.open(ModalDeleteConfirmation, {
      backdrop: 'static', backdropClass: 'customBackdrop',  centered: true,
    });
    activeModal.componentInstance.message = `Êtes-vous sûr de vouloir supprimer le service "${this.selectedUnit.name}" ?`;
    activeModal.result.then(() => {
      this.utilsService.showSpinner();
      this.structureService.deleteStructureUnit(this.selectedUnit).subscribe({
        next : () => {
          this.toastService.show(`Le service "${this.selectedUnit.name}" a été supprimé.`, { classname: 'bg-success text-white', delay: 3000 });
          this.loadStructureList();
        },
        error : () => {
          this.toastService.show(`Le service "${this.selectedUnit.name}" n'a pas pu être supprimé.`, { classname: 'bg-warning text-white', delay: 3000 });
          this.utilsService.hideSpinner();
        }
      });
    })
  }
}