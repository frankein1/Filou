// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit} from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { DocumentService } from 'src/app/shared/services/document.service';
import { UtilsService } from 'src/app/shared';
import { DocumentDto, DocumentPermission } from 'src/app/shared/models/document-dto';
import { ToastService } from 'src/app/shared/services/toast.service';
import { SouvenirService } from '../../service/souvenir.service';
import { SouvenirsByYearDto } from 'src/app/shared/models/souvenirs-by-year-dto';
import {  Observable, switchMap, take } from 'rxjs';
import { ProfileService } from 'src/app/profile/service/profile.service';
import { ProfileData } from 'src/app/profile/dto/profile.interface';
import { SouvenirComponent } from '../../souvenir.component';
import { Router } from '@angular/router';
import {TagColor, TagSize} from "../../../shared/constants/tag.enum";

@Component({
  selector: "app-souvenir-list",
  templateUrl: "./souvenir-list.component.html",
  styleUrl: "./souvenir-list.component.scss",
})
export class SouvenirListComponent implements OnInit {
  error$: Observable<boolean>;
  souvenirsByYear: SouvenirsByYearDto[];
  profileData: ProfileData;
  rootSouvenirsAlbum: DocumentDto;

  constructor(
    private documentService: DocumentService,
    private ngbModal: NgbModal,
    private souvenirService: SouvenirService,
    private utilsService: UtilsService,
    private profileService: ProfileService,
    private toastService: ToastService,
    private router: Router,
    private parent: SouvenirComponent) {
    }

  ngOnInit() {
    this.parent.toggleHeaderMenu(true);
    this.error$ = this.souvenirService.error$;
    this.utilsService.showSpinner();

    this.souvenirService.albums$.subscribe((albums: DocumentDto[]) => {
      if (albums) {
        this.rootSouvenirsAlbum = albums.filter(f => f.name === SouvenirService.ALL_SOUVENIRS_ALBUM)[0];
      }
    });

    //Load child data
    this.profileService.profileData$.pipe(
      switchMap((profileData) => {
        this.profileDataLoaded(profileData);
        //Load souvenirs
        return this.documentService.getAllSouvenirs();
      })
    ).subscribe({
      next: (souvenirs) => this.souvenirsLoaded(souvenirs),
      error : (error) => this.souvenirsError(error)
    });
  }

  loadSouvenirs() {
    this.utilsService.showSpinner();
    this.documentService.getAllSouvenirs().subscribe({
      next: (souvenirs) => this.souvenirsLoaded(souvenirs),
      error : (error) => this.souvenirsError(error)
    });
  }

  souvenirsError(error: any): void {
      console.error(error);
      this.souvenirService.setError(true);
      this.utilsService.hideSpinner();
  }

  profileDataLoaded(profileData: ProfileData) {
    this.profileData = profileData;
  }

  hasWritePermission(): boolean {
    return this.rootSouvenirsAlbum?.permissions.includes(DocumentPermission.WRITE)
      && this.souvenirService.hasWritePermissionOnSouvenirs();
  }

  souvenirsLoaded(souvenirsByYear: SouvenirsByYearDto[]) {
    this.souvenirsByYear = souvenirsByYear;
    this.souvenirsByYear.forEach(souvenirByYear => {
      if (this.profileData?.identity?.dateOfBirth) {
        const age = souvenirByYear.year - new Date(this.profileData.identity.dateOfBirth).getFullYear();
        souvenirByYear.age = age < 0 ? 0 : age;
        souvenirByYear.ageInString = souvenirByYear.age < 1 ? souvenirByYear.age + " an" : souvenirByYear.age + " ans";
      }
    });
    this.utilsService.hideSpinner();
  }

  getAllSouvenirs(): DocumentDto[] {
    return this.souvenirsByYear.flatMap((sYear) =>
      sYear.souvenirsByMonth.flatMap((sMonth) => sMonth.souvenirs)
    );
  }

  onClickSouvenir(event: { souvenir: DocumentDto, selected: boolean }) {
    this.souvenirService.goToSouvenirDetail(event.souvenir);
  }

  openAddSouvenirPopup() {
    const activeModal = this.souvenirService.buildUploadPopup();
    activeModal.result.then((fileName) => {
      this.toastService.show(`Le document "${fileName}" a bien été téléchargé.`, {
        classname: "bg-success text-white", delay: 3000});
      this.loadSouvenirs();
    });
  }

  getMonthName(dateString : string) {
    const options: Intl.DateTimeFormatOptions = { month: 'long' };
    const formatter = new Intl.DateTimeFormat('fr-FR', options);
    const month = formatter.format(new Date(dateString));
    return month.charAt(0).toUpperCase() + month.slice(1);
  }

    protected readonly TagColor = TagColor;
  protected readonly TagSize = TagSize;
}
