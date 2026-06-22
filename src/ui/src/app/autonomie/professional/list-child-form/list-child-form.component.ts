// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit, TemplateRef, ViewChild} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {NgbModal} from '@ng-bootstrap/ng-bootstrap';
import {InvitationFormComponent} from '../../popup/invitation-form/invitation-form.component';
import {AutonomyDto} from '../../dto/AutonomyDto';
import {ChildrenFormDto} from '../../dto/ChildrenFormDto';

import {AutonomyService} from '../../service/autonomie.service';
import {AnswerService} from "../../child/service/answer_service";
import {User} from 'src/app/shared/models/user';
import {AuthentificationService, UtilsService} from 'src/app/shared';
import {ChildService} from 'src/app/child/service/child.service';
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";
import {
  TableInformations, TableRow
} from "../../../shared/component/table/enums/table-informations";

@Component({
  selector: 'app-autonomie',
  templateUrl: './list-child-form.component.html',
  styleUrl: './list-child-form.component.scss'
})
export class ListChildFormComponent implements OnInit {

  @ViewChild('formSubMenu', { static: true }) formSubMenu!: TemplateRef<any>;
  @ViewChild('formStatusCell', { static: true }) formStatusCell!: TemplateRef<any>;
  @ViewChild('formChildCell', { static: true }) formChildCell!: TemplateRef<any>;

  autonomyData: AutonomyDto;
  childrenFormsData: ChildrenFormDto[];

  //Pagination
  pageData: any[] = []
  firstElement: number;
  secondElement: number;
  totalItems = 0;
  pageSize = 8;
  currentPage = null;
  totalPages: number = 0;
  pageNumbers = [];
  childsFormToShow: ChildrenFormDto[] = [];
  filteredChildren: ChildrenFormDto[] = [];
  isEmptySearch: boolean = true;
  sortColumn: string = 'childName';
  sortDirection: string = 'asc';

  paginationRange: (number | string)[] = [];

  autonomyChildInformations: TableInformations;

  user: User;
  isChildSelected: string;
  childId: string;

  constructor(
    private router: Router,
    private ngbModal: NgbModal,
    private autonomyService: AutonomyService,
    private answerService: AnswerService,
    private authentificationService: AuthentificationService,
    private route: ActivatedRoute,
    private childService: ChildService,
    private navigationService: NavigationService
  ) {
    if (!this.currentPage) {
      this.currentPage = 1;
    }
  }

  ngOnInit() {
    this.user = JSON.parse(sessionStorage.getItem("securityUser"))
    this.route.queryParams.subscribe(params => {
      this.isChildSelected = params['isChildSelected'];
    });

    this.currentPage = 1;

    if (this.isChildSelected === 'true') {
      this.childId = this.childService.getSelectedChidId().toString();
      this.loadDatas(this.childId);
      this.loadChildrenForm(this.childId);
    } else {
      this.loadDatas('');
      this.loadChildrenForm('');
    }

  }

  loadChildrenForm(childId: string) {
    this.autonomyService.getChildrenForm(this.currentPage - 1, this.pageSize, childId).subscribe(
      response => {
        this.pageData = Object.values(response);
        this.childrenFormsData = [...response.content];
        this.paginateData();
        this.sortByDefault(this.sortColumn);

        this.initChildTable();
      }
    )
  }

  private initChildTable(): void {
    this.autonomyChildInformations = new TableInformations();
    if(this.isChildSelected === 'true'){
      this.autonomyChildInformations.header = {
        headers:  [
          { label: 'Motif du questionnaire', key: 'formMotif', isSortable: true },
          { label: 'Envoyé le', key: 'sendDate', isSortable: true },
          { label: 'Status', key: 'formStatus', isSortable: true },
          { label: 'Commencé le', key: 'startDate', isSortable: true },
          { label: 'Finalisé le', key: 'endDate', isSortable: true }
        ],
        action: {
          id: "send-form",
          label: 'Inviter à remplir un nouveau questionnaire',
          action: () => this.openModalInvitation(),
          isEnabled: this.userHasPermission('AUTONOMY_MANAGE_EDIT'),
        },
        searchLabel: "Rechercher un enfant"
      }
      this.autonomyChildInformations.rowElements = [];

      this.childrenFormsData.forEach((childForm) => {
        const rowElement = new TableRow();
        rowElement.cells = [
          {value: childForm.formName ? childForm.formName : '-'},
          {value: childForm.sentDate ? new Date(childForm.sentDate).toLocaleDateString('fr-FR') : '-'},
          {value: childForm.status, cellTemplate: this.formStatusCell},
          {value: childForm.startedDate ? new Date(childForm.startedDate).toLocaleDateString('fr-FR') : '-'},
          {value: childForm.endedDate ? new Date(childForm.endedDate).toLocaleDateString('fr-FR') : '-'},
          {value: childForm, cellTemplate: this.formSubMenu }
        ];

        this.autonomyChildInformations.rowElements.push(rowElement);
      });
    }
    else{
      this.autonomyChildInformations.header = {
        headers:  [
          { label: "Enfant", key: 'childName', isSortable: true },
          { label: 'Motif du questionnaire', key: 'formMotif', isSortable: true },
          { label: 'Envoyé le', key: 'sendDate', isSortable: true },
          { label: 'Status', key: 'formStatus', isSortable: true },
          { label: 'Commencé le', key: 'startDate', isSortable: true },
          { label: 'Finalisé le', key: 'endDate', isSortable: true }
        ],
        action: {
          id: "send-form",
          label: 'Inviter à remplir un nouveau questionnaire',
          action: () => this.openModalInvitation(),
          isEnabled: this.userHasPermission('AUTONOMY_MANAGE_EDIT'),
        },
        searchLabel: "Rechercher un enfant"
      }
      const newAutonomyChildInformations = {
        ...this.autonomyChildInformations,
        rowElements: this.childrenFormsData.map((childForm) => {
          const rowElement = new TableRow();
          rowElement.cells = [
            {value: childForm, cellTemplate: this.formChildCell, valueForSearch: childForm.childName + ' ' + childForm.childAge},
            {value: childForm.formName ? childForm.formName : '-'},
            {value: childForm.sentDate ? new Date(childForm.sentDate).toLocaleDateString('fr-FR') : '-'},
            {value: childForm.status, cellTemplate: this.formStatusCell},
            {value: childForm.startedDate ? new Date(childForm.startedDate).toLocaleDateString('fr-FR') : '-'},
            {value: childForm.endedDate ? new Date(childForm.endedDate).toLocaleDateString('fr-FR') : '-'},
            {value: childForm, cellTemplate: this.formSubMenu}
          ];
          return rowElement;
        })
      };

      this.autonomyChildInformations = newAutonomyChildInformations;
    }
  }

  loadDatas(childId: string) {
    this.autonomyService.getData(childId).subscribe(
      response => {
        this.autonomyData = response;
      }
    )
  }

  openModalInvitation() {
    const activeModal = this.ngbModal.open(InvitationFormComponent, { size: 'lg', centered: true, backdrop: 'static' });

    activeModal.componentInstance.autonomyData = this.autonomyData;
    activeModal.componentInstance.proId = this.user.idUser;

    activeModal.result.then(
      (response) => {
        this.isChildSelected === 'true' ? this.loadDatas(this.childId) :
          this.loadDatas('');
        this.isChildSelected === 'true' ? this.loadChildrenForm(this.childId) :
          this.loadChildrenForm('');
      },
      (reason) => { }
    );
  }

  isComplete(statut: string): boolean {
    return statut === "Finalisé"
  }

  searchChild(value: string) {
    if (value !== '') {
      this.isEmptySearch = false;
      this.filteredChildren = [];
      this.childrenFormsData.forEach(child => {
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

  sortByDefault(column: string): void {
    if (!this.childrenFormsData || !Array.isArray(this.childrenFormsData) || this.childrenFormsData.length === 0) {
      console.error("Invalid or empty data for sorting");
      return;
    }
  
    // Perform sorting
    this.sortingColumn(column, this.childrenFormsData);
  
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

    const data = this.isEmptySearch ? this.childrenFormsData : this.filteredChildren;

    this.sortingColumn(column, data);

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

  //Pagination

  paginateData() {
    this.totalPages = this.isEmptySearch ? this.pageData[1].totalPages : Math.ceil(this.filteredChildren.length / this.pageSize);
    this.totalItems = this.isEmptySearch ? this.pageData[1].totalElements : this.filteredChildren.length;
    this.pageNumbers = Array.from({ length: this.totalPages }, (_, i) => i + 1);
    const sliceStart = (this.currentPage - 1) * this.pageSize;
    this.childsFormToShow = this.isEmptySearch ?
      this.childrenFormsData.slice(sliceStart, sliceStart + this.pageSize) :
      this.filteredChildren.slice(sliceStart, sliceStart + this.pageSize);
    this.firstElement = ((this.currentPage - 1) * this.pageSize) + 1;
    this.secondElement = (this.pageSize * this.currentPage) > this.totalItems ? this.totalItems : (this.pageSize * this.currentPage);
    this.setPaginationRange();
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
      this.secondElement = this.childrenFormsData.length;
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
      this.secondElement = this.childrenFormsData.length;
      this.paginateData();
    }
  }

  hasExportPermission(): boolean {
    return this.userHasPermission('AUTONOMY_EXPORT');
  }

  exportAsDocument(childFormDto: ChildrenFormDto) {
    this.answerService.exportAsDocument(childFormDto.answerFormId);
  }

  viewEvent(childFormDto: ChildrenFormDto) {
    this.answerService.setAnswerFormId(childFormDto.answerFormId);
    this.answerService.setFormId(childFormDto.formId);
    this.answerService.updateAllDatas().then(() => {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_WATCH, {
        answerFormId: childFormDto.answerFormId,
        formId: childFormDto.formId
      });
    });
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  protected readonly UtilsService = UtilsService;
}