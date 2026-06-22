// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit, TemplateRef, ViewChild} from '@angular/core';
import {ChildService} from '../service/child.service';
import {Subscription} from 'rxjs';
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {CreateUserModalComponent} from './popup/create-user-modal/create-user-modal.component';
import {SecurityService} from 'src/security/service/oauth-security.service';
import {AuthentificationService, UtilsService} from 'src/app/shared';
import {ToastService} from 'src/app/shared/services/toast.service';
import {UserService} from 'src/app/shared/services/userService';
import {User} from 'src/app/shared/models/user';
import {NavigationService} from "../../shared/services/navigation.service";
import {childrenDisplayType} from '../dto/childrenDisplayType.interface';
import {EnumVaultCreationStatus, EnumVaultTransferStatus} from "../../shared/constants/vaults-enums";
import {CreateVaultModalComponent} from "./popup/create-vault-modal/create-vault-modal.component";
import {VaultClientDto} from "../dto/vaultClientDto";
import {TagColor, TagLogo, TagSize} from "../../shared/constants/tag.enum";
import {LinkLogo, LinkSize, LinkVariant} from "../../shared/constants/link.enum";
import {ChildResponsiveService} from "../service/child-responsive.service";
import {ChildReferent} from "../dto/referent.interface";
import {FamilyAssistEduc} from "../dto/familyAssistEduc.interface";
import {OfficerDirectionDept} from "../dto/officerDirectionDept.interface";
import {
  TableInformations,
  TableRow
} from "../../shared/component/table/enums/table-informations";
import {ProChildTableLocation} from "../../shared/component/table/enums/pro.child.enums";
import { Child } from '../../shared/models/user';
import { Family } from 'src/app/profile/dto/identity.interface';

@Component({
  selector: 'app-child',
  templateUrl: './child.component.html',
  styleUrl: './child.component.scss'
})
export class ChildComponent implements OnInit {

  
  @ViewChild('childNameCell', {static: true}) childNameCell!: TemplateRef<any>;
  @ViewChild('createUserCell', {static: true}) createUserCell!: TemplateRef<any>;
  @ViewChild('placementLocationCell', {static: true}) placementLocationCell!: TemplateRef<any>;
  @ViewChild('placementTypeOfCareCell', {static: true}) placementTypeOfCareCell!: TemplateRef<any>;
  @ViewChild('selectChildCell', {static: true}) selectChildCell!: TemplateRef<any>;
  @ViewChild('parentsCell', {static: true}) parentsCell!: TemplateRef<any>;
  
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
  childrensData: ChildReferent[] | FamilyAssistEduc[] | OfficerDirectionDept[] = [];
  childsToShow: ChildReferent[] | FamilyAssistEduc[] | OfficerDirectionDept[] = [];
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

  tableInformations: TableInformations = null;
  isPageLoaded = false;

  protected switchVaultLogo: Map<string,boolean> = new Map();

  private childrenSubscription: Subscription;

  child: {
    siblingsName: string;
    collapsed: boolean;
  } = { siblingsName: '', collapsed: true };

  isMobile = window.innerWidth <= 992;

  constructor(private childService: ChildService,
    private childResponsiveService: ChildResponsiveService,
    private toastService: ToastService,
    private utilsService: UtilsService,
    private userService: UserService,
    private securityService: SecurityService,
    private modalService: NgbModal,
    private authentificationService: AuthentificationService,
    private navigationService: NavigationService) { }

  ngOnInit() {
    this.utilsService.showSpinner();
    this.initInfosUser();
    this.loadItems();

    window.addEventListener('resize', () => {
      this.isMobile = window.innerWidth <= 992;
      this.updateResponsiveLimit();
    });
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
    this.totalPages = this.isEmptySearch ? this.pageData[0].totalPages : Math.ceil(this.filteredChildren.length / this.pageSize);
    const sliceStart = (this.currentPage - 1) * this.pageSize;
    this.totalChildren = this.isEmptySearch ? this.childrensData.length : this.filteredChildren.length
    this.childsToShow = this.isEmptySearch ? this.childrensData.slice(sliceStart, sliceStart + this.pageSize) : this.filteredChildren.slice(sliceStart, sliceStart + this.pageSize);
    this.secondElement = (this.pageSize * this.currentPage) > this.totalChildren ? this.totalChildren : (this.pageSize * this.currentPage);
    this.setPaginationRange();
  }

  loadItems(): void {
      this.switchVaultLogo =new Map<string, boolean>();
      this.childrenSubscription = this.childService.getChildren(this.currentPage - 1, this.pageSize).subscribe(
      childrensFromBack => {
        this.childrenDisplayType = Object.keys(childrensFromBack)[0]
        //this.updateUserProfileFlags();
        this.updateChildrenDisplayType();
        this.pageData = Object.values(childrensFromBack);

        this.actorType = this.getActorType(this.pageData);

        if(this.childrenDisplayType === childrenDisplayType.TABLE) {
          this.childrensData = [...this.pageData[0].content[0]] as OfficerDirectionDept[];
        }
        else if(this.childrenDisplayType === childrenDisplayType.CARD_FAMILY) {
          this.childrensData = [...this.pageData[0].content[0]] as FamilyAssistEduc[];
        }
        else if( this.childrenDisplayType === childrenDisplayType.CARD_PRO) {
          this.childrensData = [...this.pageData[0].content[0]] as ChildReferent[];
        }

        if (!this.isDisplayCardPro && !this.isDisplayCardFamily) {
          this.initTableInformations();
        } else {this.childsToShow = this.childrensData}

        this.totalChildren = this.childrensData.length
        this.totalChildsToShow = this.childsToShow.length;
        this.firstElement = 1;
        this.secondElement = this.totalChildsToShow;
        this.currentPage = 1;

        this.pageData[0].content[0].forEach(child => {
          this.switchVaultLogo.set(child.childId, false);
        });
        this.isPageLoaded = true;
        this.utilsService.hideSpinner();
      },
      error => {
        this.utilsService.hideSpinner();
        this.isPageLoaded = true;
        console.error("Error:", error);
      }
    );
  }

  initTableInformations(){
    if (!this.isDisplayCardPro && !this.isDisplayCardFamily) {
      this.tableInformations = new TableInformations();
      this.tableInformations.header = {
        headers:  [
          {
            label: 'Enfant',
            key: 'child',
            isSortable: true
          },
          {
            label: 'Parents',
            key: 'parents',
            isSortable: false
          },
          {
            label: 'Lieu de prise en charge',
            key: 'locationOfCare',
            isSortable: true
          },
          {
            label: 'Type de prise en charge',
            key: 'typeOfCare',
            isSortable: true
          },
          {
            label: 'Référent ASE',
            key: 'referent',
            isSortable: true
          },
          {
            label: 'Ville',
            key: 'city',
            isSortable: true
          },
          {
            label: 'Fratrie',
            key: 'siblingsName',
            isSortable: true,
          }
        ],
        searchLabel: 'Rechercher un enfant'
      }
      this.tableInformations.rowElements = [];

      this.childrensData.forEach(elem => {
        const row = new TableRow();
        row.cells = [];
        
        row.cells.push({
          value: elem,
          cellTemplate: this.childNameCell,
          valueForSearch: elem.childName
        });
        row.cells.push({
          value: elem,
          cellTemplate: this.parentsCell 
        });
        row.cells.push({
          value: elem.placement,
          cellTemplate: this.placementLocationCell,
          valueForSearch: elem.placement.length > 0 ? this.getDistinctTypeOfCare(elem.placement).join(', ') : ''
        });
        row.cells.push({
          value: elem.placement,
          cellTemplate: this.placementTypeOfCareCell,
          valueForSearch: elem.placement.length > 0 ? this.getDistinctPlacement(elem.placement).join(', ') : ''
        });
        row.cells.push({
          value: elem.referentsName
        });
        row.cells.push({
          value: elem.city
        });
        row.cells.push({
          value: this.getTruncatedSiblings(elem.siblingsNumber)
        });
        row.cells.push({
          value: elem,
          cellTemplate: this.selectChildCell
        });
        this.tableInformations.rowElements.push(row);
      });

      this.paginateData()
      this.sortByDefault(this.sortColumn);
    }
  }
  getActorType(children: any): string {
    if (children[0] && children[0].content[0] && children[0].content[0][0]) {
      return children[0].content[0][0].actorType;
    }
    return "Référent(s) ASE";
  }

  selectChild(childId: number, childName: string): void {
    this.utilsService.showSpinner();
    this.childService.setSelectedChildId(childId, childName);
    this.securityService.reloadUser().subscribe({
      next: (user) => {
        this.userService.publishUser();
        this.utilsService.hideSpinner();
        const navigationPage = this.authentificationService.getFirstGrantedPageChildSelected(user);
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
    return this.childResponsiveService.getResponsiveCharLimit();
  }

  getTruncatedSiblings(siblingsNames: string): string {
    return this.childResponsiveService.getTruncatedSiblings(siblingsNames);
  }

  hasMoreSiblings(siblingsNames: string): boolean {
    return this.childResponsiveService.hasMoreSiblings(siblingsNames);
  }

  additionalSiblings(siblingsNames: string): number {
   return this.childResponsiveService.additionalSiblings(siblingsNames);
  }

  updateResponsiveLimit() {
    this.child.siblingsName = this.getTruncatedSiblings(this.child.siblingsName);
  }

  openCreateFamilyAccountModal(childId: number, family: Family) {
    family.childId = childId;
    this.openCreateAccountModal(family);
  }

  openCreateChildAccountModal(child: ChildReferent) {
    this.openCreateAccountModal(undefined, child);
  }

  private openCreateAccountModal(family?: Family, child?: ChildReferent) {
    const modalRef = this.modalService.open(CreateUserModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    if (family) {
      modalRef.componentInstance.family = family;
    }
    if (child) {
      modalRef.componentInstance.child = child;
    }
    modalRef.result.then(
      () => {
          this.loadItems();
      },
      (reason) => { }
    );
  }

  openCreateVaultModal(customChild: any) {
    const modalRef = this.modalService.open(CreateVaultModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.customChildDto = customChild;
    modalRef.componentInstance.vaultClientToCreate.subscribe((vaultClient: VaultClientDto) => {
      this.createVaultEnv(vaultClient);
      modalRef.close();
    });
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

  // VAULT_STATUS
  selectedChildId: any;
  createVaultEnv(vaultClientToCreate: VaultClientDto) {
    this.utilsService.showSpinner();
    this.childService.createVault(vaultClientToCreate).subscribe({
       next: () => {
         this.toastService.success("Coffre-fort créé avec succès");
        this.loadItems();
        this.utilsService.hideSpinner();
        },
        error: () => {
          this.toastService.error("Une erreur est survenue lors de la création du coffre-fort");
          this.utilsService.hideSpinner();
        }
    })
  }

  setTransferLogoStatus(childId: string, status: boolean){
    if (this.switchVaultLogo.has(childId)) {
      this.switchVaultLogo.set(childId, status);
    }
  }

  getTransferLogoStatus(childId: string): boolean {
    return this.switchVaultLogo.get(childId) || false;
  }

  isVaultCreated(child){
    return child.vaultCreationStatus === EnumVaultCreationStatus.VAULT_CREATED;
  }

  canShowCreateVault(customChildDto: any): boolean {
    return this.authentificationService.userHasPermission('VAULT_EDIT') &&
        customChildDto.vaultCreationStatus === EnumVaultCreationStatus.VAULT_NOT_CREATED
        && customChildDto.userExists
  }

  canShowVaultInformations(child): boolean {
    return this.isVaultCreated(child) && 
       (this.authentificationService.userHasPermission('VAULT_VIEW') || 
        this.authentificationService.userHasPermission('VAULT_EDIT'));
  }

  getVaultCreationStatusIcon(vaultCreationStatus: string) {
    switch (vaultCreationStatus) {
        case EnumVaultCreationStatus.VAULT_CREATED:
            return 'vault_creation_complete.svg';
        case EnumVaultCreationStatus.VAULT_NOT_CREATED:
            return 'vault_creation_not_created.svg';
        default:
            return '';
    }
  }

  getVaultTransferStatusIcon(vaultTransferStatus: string) {
    switch (vaultTransferStatus) {
        case EnumVaultTransferStatus.COMPLETED:
            return 'vault_transfer_complete.svg';
        case EnumVaultTransferStatus.PENDING:
            return 'vault_transfer_pending.svg';
        case EnumVaultTransferStatus.ERROR_GENERAL:
            return 'vault_transfer_error.svg';
        case EnumVaultTransferStatus.ERROR_QUOTA_EXCEEDED:
            return 'vault_transfer_error.svg';
        case EnumVaultTransferStatus.PROCESSING:
            return 'vault_transfer_processing.svg';
        default:
            return '';
    }
  }

  getVaultCreationStatusLabel(vaultTransferStatus: string) {
    switch (vaultTransferStatus) {
        case EnumVaultCreationStatus.VAULT_CREATED:
            return 'Coffre-fort sécurisé créé';
        case EnumVaultCreationStatus.VAULT_NOT_CREATED:
            return 'Coffre-fort sécurisé non créé';
        default:
            return '';
    }
  }

  getVaultTransferStatusLabel(vaultTransferStatus: string, vaultCreationStatus: string): string {
    if(this.hasPermission("VAULT_EDIT") && vaultTransferStatus === EnumVaultTransferStatus.NOT_INITIALIZED && vaultCreationStatus === EnumVaultCreationStatus.VAULT_NOT_CREATED) {
        return 'Vous devez d\'abord créer le coffre-fort sécurisé';
    }
    switch (vaultTransferStatus) {
        case EnumVaultTransferStatus.NOT_INITIALIZED:
            return 'Transfert non initialisé';
        case EnumVaultTransferStatus.COMPLETED:
            return 'Transfert terminé';
        case EnumVaultTransferStatus.PENDING:
            return 'Transfert en attente';
        case EnumVaultTransferStatus.ERROR_GENERAL:
            return 'Erreur lors du transfert';
        case EnumVaultTransferStatus.ERROR_QUOTA_EXCEEDED:
            return 'Erreur lors du transfert : quota dépassé';
        case EnumVaultTransferStatus.PROCESSING:
            return 'Transfert en cours';
        default:
            return '';
    }
  }

  getPlacementSvg(location: string): string {
    switch (location) {
      case 'Structure Collective':
        return 'assets/images/listChildren/Structure.svg';
      case 'Assistant familial':
        return 'assets/images/listChildren/Family-Assistant.svg';
      case 'Famille':
        return 'assets/images/listChildren/Family.svg';
      case 'Internat (scolaire)':
        return 'assets/images/listChildren/Internat.svg';
      case 'Structure médico- sociale / Structure de Soin':
        return 'assets/images/listChildren/Medic-Social.svg';
      case 'Service appartement ':
        return 'assets/images/listChildren/Appartment.svg';

      default:
        return 'assets/images/listChildren/Waiting.svg';
    }
  }
  protected readonly TagSize = TagSize;
  protected readonly TagColor = TagColor;
  protected readonly TagLogo = TagLogo;
    protected readonly LinkSize = LinkSize;
  protected readonly LinkVariant = LinkVariant;
  protected readonly LinkLogo = LinkLogo;

  protected readonly ProChildTableLocation = ProChildTableLocation;

  getLocationOfCare(location: string): ProChildTableLocation {
    const entry = Object.entries(ProChildTableLocation)
        .find(([_, value]) => value === location);
    return entry ? entry[1] as ProChildTableLocation : undefined;
  }

  protected readonly console = console;

  getDistinctTypeOfCare(value) {
    return value.map(v => v.typeOfCare).filter((type, index, self) => self.indexOf(type) === index);
  }

  getDistinctPlacement(value) {
    return value.map(v => v.location).filter((loc, index, self) => self.indexOf(loc) === index);
  }
}
