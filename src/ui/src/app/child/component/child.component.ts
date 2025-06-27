// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import { ChildService } from '../service/child.service';
import { Subscription } from 'rxjs';
import { Router } from '@angular/router';
import { NgbModal } from "@ng-bootstrap/ng-bootstrap";
import { CreateUserModalComponent } from './popup/create-user-modal/create-user-modal.component';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { AuthentificationService, UtilsService } from 'src/app/shared';
import { ToastService } from 'src/app/shared/services/toast.service';
import { UserService } from 'src/app/shared/services/userService';
import { User } from 'src/app/shared/models/user';
import { AutonomyService } from 'src/app/autonomie/service/autonomie.service';
import { da } from 'date-fns/locale';
import { NavigationEnum } from "../../shared/constants/navigation.enum";
import { NavigationService } from "../../shared/services/navigation.service";
import { childrenDisplayType } from '../dto/childrenDisplayType.interface';

@Component({
  selector: 'app-child',
  templateUrl: './child.component.html',
  styleUrl: './child.component.scss'
})
export class ChildComponent {

  pageData: any[] = []
  totalChildsToShow = 0;
  pageSize = 10;
  currentPage = 1;
  totalPages: number;
  response: Response = null;
  childrenDisplayType: string

  isDisplayCardPro: boolean = false;
  isDisplayCardFamily: boolean = false;
  isDisplayTable: boolean = false;

  array = []
  childrensData = [];
  childsToShow = [];
  filteredChildren: any[] = [];
  totalChildren: number

  firstElement: number;
  secondElement: number;
  user: User;
  isEmptySearch: boolean = true;

  paginationRange: (number | string)[] = [];

  searchQuery: string = '';
  actorType: string;

  sortColumn: string = 'childName';
  sortDirection: string = 'asc';

  private childrenSubscription: Subscription;

  child: {
    siblingsName: string;
    collapsed: boolean;
  } = { siblingsName: '', collapsed: true };


  constructor(private childService: ChildService,
    private router: Router,
    private toastService: ToastService,
    private utilsService: UtilsService,
    private userService: UserService,
    private securityService: SecurityService,
    private modalService: NgbModal,
    private authentificationService: AuthentificationService,
    private navigationService: NavigationService) { }

  ngOnInit() {
    this.initInfosUser();
    this.loadItems();

    window.addEventListener('resize', () => this.updateResponsiveLimit());
  }

  initInfosUser() {
    this.authentificationService.getCurrentUser().subscribe((user: User) => {
      this.user = user;
    });
  }

  hasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  paginateData() {
    this.totalPages = this.isEmptySearch ? this.pageData[0].page.totalPages : Math.ceil(this.filteredChildren.length / this.pageSize);
    const sliceStart = (this.currentPage - 1) * this.pageSize;
    this.totalChildren = this.isEmptySearch ? this.childrensData.length : this.filteredChildren.length
    this.childsToShow = this.isEmptySearch ? this.childrensData.slice(sliceStart, sliceStart + this.pageSize) : this.filteredChildren.slice(sliceStart, sliceStart + this.pageSize);
    this.secondElement = (this.pageSize * this.currentPage) > this.totalChildren ? this.totalChildren : (this.pageSize * this.currentPage);
    this.setPaginationRange();
  }

  loadItems(): void {
    this.childrenSubscription = this.childService.getChildren(this.currentPage - 1, this.pageSize).subscribe(
      childrensFromBack => {

        this.childrenDisplayType = Object.keys(childrensFromBack)[0]
        //this.updateUserProfileFlags();
        this.updateChildrenDisplayType();
        this.pageData = Object.values(childrensFromBack);

        this.actorType = this.getActorType(this.pageData);

        this.childrensData = [...this.pageData[0].content[0]];
        if (!this.isDisplayCardPro && !this.isDisplayCardFamily) {
          this.paginateData()
          this.sortByDefault(this.sortColumn);
        }
        else {
          this.childsToShow = this.childrensData
        }
        this.totalChildren = this.childrensData.length
        this.totalChildsToShow = this.childsToShow.length;
        this.firstElement = 1;
        this.secondElement = this.totalChildsToShow;
        this.currentPage = 1;


      },
      error => console.error("Error:", error)
    );
  }

  getActorType(children: any): string {
    if (children[0] && children[0].content[0] && children[0].content[0][0]) {
      return children[0].content[0][0].actorType;
    }
    return "Référent(s) ASE";
  }

  selectChild(childId: number, childName: string) {
    this.utilsService.showSpinner();
    this.childService.setSelectedChildId(childId, childName);
    this.securityService.reloadUser().subscribe({
      next: (user) => {
        this.userService.publishUser();
        this.utilsService.hideSpinner();
        const navigationPage = this.authentificationService.getFirstGrantedChildPage(user);
        this.navigationService.relativeNavigateTo(navigationPage);
      }, error: () => {
        this.childService.clearChildId();
        this.utilsService.hideSpinner();
        this.toastService.show("Erreur lors de la sélection de l'enfant", { classname: 'bg-danger text-light', delay: 5000 });
      }
    });
  }

  updateChildrenDisplayType() {
    this.isDisplayCardPro = this.childrenDisplayType === childrenDisplayType.CARD_PRO;
    this.isDisplayCardFamily = this.childrenDisplayType === childrenDisplayType.CARD_FAMILY;
    this.isDisplayTable = this.childrenDisplayType === childrenDisplayType.TABLE;
  }


  setPaginationRange(): void {
    const totalPagesToShow = 8;
    const range: (number | string)[] = [];

    if (this.totalPages <= totalPagesToShow) {
      this.paginationRange = Array.from({ length: this.totalPages }, (_, i) => i + 1);
      return;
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

    this.paginationRange = range;
  }

  navigateToPage(page: number, event: Event) {
    event.preventDefault();

    if (page >= 1 && page < this.totalPages) {
      this.currentPage = page;

      this.firstElement = ((page - 1) * this.pageSize) + 1;
      this.secondElement = page * this.pageSize;
      this.paginateData();

    } else if (page === this.totalPages) {
      this.currentPage = page;
      this.firstElement = ((page - 1) * this.pageSize) + 1;
      this.secondElement = this.childrensData.length;
      this.paginateData();
    }
  }

  prevPage(event: Event) {
    event.preventDefault();
    this.currentPage--;

    if (this.currentPage >= 1) {
      this.firstElement = ((this.currentPage - 1) * this.pageSize) + 1;
      this.secondElement = this.currentPage * this.pageSize;

      this.paginateData();
    }
  }

  nextPage(event: Event) {
    event.preventDefault();
    this.currentPage++;

    if (this.currentPage < this.totalPages) {
      this.firstElement = ((this.currentPage - 1) * this.pageSize) + 1;
      this.secondElement = this.currentPage * this.pageSize;

      this.paginateData();
    } else if (this.currentPage === this.totalPages) {

      this.firstElement = ((this.currentPage - 1) * this.pageSize) + 1;
      this.secondElement = this.childrensData.length;
      this.totalChildren = this.childrensData.length
      this.paginateData();
    }
  }

  // Fonction pour obtenir la longueur dynamique en fonction de la largeur de l'écran
  getResponsiveCharLimit(): number {
    const screenWidth = window.innerWidth;

    // Small and Medium screen sizes
    if (screenWidth < 576) return 120;   // Small screen size
    if (screenWidth < 768) return 145;   // Medium screen size

    // Fixed character limits for screens <= 1440px and >= 1900px
    if (screenWidth >= 2200) return Infinity; // Display all text for screens >= 2200px
    if (screenWidth >= 1900) return 143; // Limit for large screens 1900px up to < 2200px

    // Responsive reduction for screens between 1440px and 1900px
    if (screenWidth <= 1900 && screenWidth >= 1440) {
      const reduction = Math.floor((1900 - screenWidth) / 11);
      return Math.max(0, 140 - reduction);
    }
    // Responsive reduction for screens <= 1440px
    else if (screenWidth < 1440) {
      const reduction = Math.floor((1440 - screenWidth) / 10);
      return Math.max(0, 115 - reduction);
    }
  }

  getTruncatedSiblings(siblingsNames: string): string {
    const charLimit = this.getResponsiveCharLimit();
    return siblingsNames.length > charLimit
      ? siblingsNames.slice(0, charLimit) + '...'
      : siblingsNames;
  }

  hasMoreSiblings(siblingsNames: string): boolean {
    const charLimit = this.getResponsiveCharLimit();
    return siblingsNames.length > charLimit;
  }

  additionalSiblings(siblingsNames: string): number {
    const nameArray = siblingsNames.split(',');
    const visibleNames = this.getTruncatedSiblings(siblingsNames).split(',').length;
    return nameArray.length - visibleNames;
  }

  toggleCollapse(child: any): void {
    child.collapsed = !child.collapsed;
  }

  updateResponsiveLimit() {
    this.child.siblingsName = this.getTruncatedSiblings(this.child.siblingsName);
  }

  openCreateUserModal(childId: number, childName: string) {
    const modalRef = this.modalService.open(CreateUserModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.childName = childName;
    modalRef.componentInstance.childId = childId;

    modalRef.result.then(
      (updatedChildren) => {
        if (updatedChildren) {
          this.loadItems();
        }
      },
      (reason) => { }
    );
  }


  ngOnDestroy(): void {
    if (this.childrenSubscription) {
      this.childrenSubscription.unsubscribe();
    }
  }

  searchChildCard(value: string) {
    this.childsToShow = this.childrensData;
    if (value !== '') {
      this.isEmptySearch = false;
      this.childsToShow = [];

      this.childrensData.forEach(child => {
        if (child.childName.split(' ')[0].toLowerCase().includes(value.toLowerCase())
          || child.childName.split(' ')[1].toLowerCase().includes(value.toLowerCase())) {
          this.childsToShow.push(child);
        }
      });
    } else {
      this.isEmptySearch = true;
    }
  }

  searchChild(value: string) {
    if (value !== '') {
      this.isEmptySearch = false;
      this.filteredChildren = [];

      this.childrensData.forEach(child => {
        if (child.childName.split(' ')[0].toLowerCase().includes(value.toLowerCase())
          || child.childName.split(' ')[1].toLowerCase().includes(value.toLowerCase())) {
          this.filteredChildren.push(child);
        }
      });
    } else {
      this.isEmptySearch = true;
    }
    this.paginateData();
  }

  clearSearch() {
    this.isEmptySearch = true;
    this.searchQuery = '';

    this.paginateData()
  }

  sortByDefault(column: string): void {
    if (!this.childrensData || !Array.isArray(this.childrensData) || this.childrensData.length === 0) {
      console.error("Invalid or empty data for sorting");
      return;
    }

    // Perform sorting
    this.sortingColumn(column, this.childrensData);

    // Update the paginated data
    this.paginateData();
  }

  sortBy(column: string) {
    // Toggle the sorting direction
    if (this.sortColumn === column) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortColumn = column;
      this.sortDirection = 'asc';
    }

    const data = this.isEmptySearch ? this.childrensData : this.filteredChildren;

    if (column === 'typeOfCare' || column === 'location') {
      data.sort((a, b) => {
        const aTypeOfCare = a.placement.length > 0 ? a.placement[0].typeOfCare : '';
        const bTypeOfCare = b.placement.length > 0 ? b.placement[0].typeOfCare : '';
        return this.sortDirection === 'asc'
          ? aTypeOfCare.localeCompare(bTypeOfCare)
          : bTypeOfCare.localeCompare(aTypeOfCare);
      });
    } else {
      this.sortingColumn(column, data);
    }

    // Update paginated data after sorting
    this.paginateData();
  }

  sortingColumn(column: string, data: any[]) {
    data.sort((a, b) => {
      const aValue = a[column]?.toString().toLowerCase() || '';
      const bValue = b[column]?.toString().toLowerCase() || '';

      return this.sortDirection === 'asc'
        ? aValue.localeCompare(bValue)
        : bValue.localeCompare(aValue);
    });
  }
}
