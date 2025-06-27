// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { ChangeDetectorRef, Component, ElementRef, OnInit, QueryList, ViewChildren } from '@angular/core';
import { DocumentService } from '../shared/services/document.service';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { UtilsService } from '../shared';
import { ToastService } from '../shared/services/toast.service';
import { DocumentDto } from '../shared/models/document-dto';
import { SouvenirService } from './service/souvenir.service';
import { Observable } from 'rxjs';
import { ProfileService } from '../profile/service/profile.service';
import {NavigationEnum} from "../shared/constants/navigation.enum";

@Component({
  selector: 'app-souvenir',
  templateUrl: './souvenir.component.html',
  styleUrl: './souvenir.component.scss'
})
export class SouvenirComponent implements OnInit{

  showHeaderMenu = false;
  error$: Observable<boolean>;
  constructor(private souvenirService: SouvenirService,
      private ngbModal: NgbModal,
      private documentService: DocumentService,
      private utilsService: UtilsService,
      private profileService: ProfileService,
      private cdr: ChangeDetectorRef,
      private toastService: ToastService) {
  }

  ngOnInit() {
    this.error$ = this.souvenirService.error$;
    this.souvenirService.reloadAlbums().subscribe();
    this.profileService.loadProfileData();
  }

  toggleHeaderMenu(visible: boolean) {
    this.showHeaderMenu = visible;
    this.cdr.detectChanges();
  }

  protected readonly NavigationEnum = NavigationEnum;
}
