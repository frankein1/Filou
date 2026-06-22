// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input, OnInit } from '@angular/core';
import { DocumentService } from '../../../shared/services/document.service';
import { DocumentDto } from 'src/app/shared/models/document-dto';
import { ProfileType, User } from 'src/app/shared/models/user';
import { ChildService } from 'src/app/child/service/child.service';

@Component({
  selector: 'app-home-souvenirs',
  templateUrl: './home-souvenirs.component.html',
  styleUrl: './home-souvenirs.component.scss'
})
export class HomeSouvenirsComponent implements OnInit {

  souvenirs: DocumentDto[];
  @Input() user: User;
  noRightMessage: string = '';

  constructor(private documentService: DocumentService,
              private childService: ChildService) {
  }

  ngOnInit(): void {
    this.loadFavoriteSouvenirs();
    this.buildMessage();
  }

  imageLoaded(souvenir: DocumentDto) {
    this.documentService.loadPreview(souvenir);
  }

  loadFavoriteSouvenirs() {
    this.documentService.getFavoriteSouvenirs().subscribe({
      next: souvenirs => {
        this.souvenirs = souvenirs;
        souvenirs.forEach(souvenir => {
          souvenir.previewUrl = "assets/images/souvenirs/empty-album.svg";
        });
      },
      error: e => {
        console.error(e);
      }
    });
  }

  buildMessage(){
    this.noRightMessage = this.childService.isRoleChild(this.user) ?
      "Pour accéder à cette partie, contacte ton référent" :
      "Pour accéder à cette partie, contactez le référent de l'enfant";
  }

  hasMemoriesRight(){
    return this.user.permissionsGroups.includes("SOUVENIR");
  }
}
