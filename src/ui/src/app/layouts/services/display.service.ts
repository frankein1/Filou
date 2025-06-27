// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { of } from 'rxjs/internal/observable/of';
import { map } from 'rxjs/internal/operators/map';
import { tap } from 'rxjs/internal/operators/tap';
import { User } from 'src/app/shared/models/user';
import { AuthentificationService } from 'src/app/shared/services/authentification.service';

@Injectable({
  providedIn: 'root'
})
export class DisplayService {

  pageTitle: string;
  user : User;
  pageComment: string;
  displayEspaceLibelle = true;

  constructor(private authentificationService : AuthentificationService) {
  }

  getUser(): Observable<User> {
    if (!this.user) {
      return this.authentificationService.getCurrentUser().pipe(
        tap(user => this.user = user),
        map(user => user)
      );
    } 
    return of(this.user);
  }

  configureDisplay(pageTitle: string, pageComment: string, displayEspaceLibelle = true) {
    this.pageTitle = pageTitle;
    this.pageComment = pageComment;
    this.displayEspaceLibelle = displayEspaceLibelle;
  }
}