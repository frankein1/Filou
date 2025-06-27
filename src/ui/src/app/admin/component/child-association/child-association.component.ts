// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit, QueryList, ViewChildren} from '@angular/core';
import { AdminService } from '../../service/admin.service';
import { NgbdSortableHeader } from 'src/app/shared/directive/sortable.directive';
import { SortEvent, SortUtils } from 'src/app/shared/utils/sort-utils';
import { Child, ChildLine } from 'src/app/shared/models/user';
import { debounceTime, distinctUntilChanged, Subject, switchMap, finalize } from 'rxjs';
import { ToastService } from 'src/app/shared/services/toast.service';
import { AuthentificationService, UtilsService } from 'src/app/shared';


@Component({
  selector: "app-admin-child-association",
  templateUrl: "./child-association.component.html",
  styleUrl: "./child-association.component.scss",
})
export class AdminChildAssociationComponent implements OnInit {
  private searchSubject = new Subject<string>();
  searchQuery: string = "";
  children: ChildLine[] = [];
  childAssociationOnly = false;

  @ViewChildren(NgbdSortableHeader) headers: QueryList<NgbdSortableHeader>;

  constructor(
    private toastService: ToastService,
    private utilsService: UtilsService,
    private adminService: AdminService,
     private authentificationService: AuthentificationService
  ) {}

  ngOnInit() {
    this.searchSubject
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        switchMap((query) =>
          this.adminService.searchChild(query, this.childAssociationOnly)
        )
      )
      .subscribe((results) => {
        this.children = results;
      });
    this.reloadResults();
  }

  onSort({ column, direction }: SortEvent) {
    for (const header of this.headers) {
      if (header.sortable !== column) {
        header.direction = "";
      }
    }
    this.children = SortUtils.sortBy(this.children, column, direction);
  }

  createLinkChildAdmin(child: ChildLine) {
    this.utilsService.showSpinner();
    this.adminService.createLinkChildAdmin(child.id)
      .subscribe({
        next: () => {
          this.toastService.success("Enfant associé avec succès");
          this.reloadResults();
        },
        error: e => {
          this.utilsService.hideSpinner();
          console.error("Error setting child association with admin", e);
        }
      });
  }

  removeLinkChildAdmin(child: ChildLine) {
    this.utilsService.showSpinner();
    this.adminService.removeLinkChildAdmin(child.id)
      .subscribe({
        next: () => {
          this.toastService.success("Association retirée");
          this.reloadResults();
        },
        error: e => {
          this.utilsService.hideSpinner();
          console.error("Error removing child association with admin", e);
        }
      });
  }

  onAssociationChanged() {
    this.reloadResults();
  }

  reloadResults() {
     this.utilsService.showSpinner();
     this.adminService
      .searchChild(this.searchQuery, this.childAssociationOnly)
      .pipe(finalize(() => this.utilsService.hideSpinner()))
      .subscribe((results) => {
        this.children = results;
      });
  }

  onSearchChanged() {
    this.searchSubject.next(this.searchQuery);
  }

  clearSearch() {
    this.searchQuery = "";
    this.reloadResults();
  }

  userHasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

}

