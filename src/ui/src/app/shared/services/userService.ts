// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs/internal/Observable';
import {EnvService} from './env.service';
import { ProfileType, User } from '../models/user';
import { BehaviorSubject, catchError, throwError } from 'rxjs';
import { ErrorService } from './error.service';
import { AuthentificationService } from './authentification.service';
import { NavigationEnum } from '../constants/navigation.enum';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  isFamilyUser(user: User): boolean {
    return  user && user.profile?.type === ProfileType.Family;
  }

  isChildUser(user: User): boolean {
    return  user && user.profile?.type === ProfileType.Child;
  }

  isProfessionalUser(user: User): boolean {
    return user && user.profile?.type === ProfileType.Professional;
  }

  private userSubject = new BehaviorSubject<User>(null);
  user$  = this.userSubject.asObservable();

  private readonly URI;

  constructor(
    private http: HttpClient,
    private errorService: ErrorService,
    private env: EnvService) {
    this.URI = `${this.env.apiUrl}/user`;
  }

  public publishUser(){
    if (sessionStorage.getItem("securityUser")) {
      const user =  JSON.parse(sessionStorage.getItem("securityUser"));
      this.userSubject.next(user);
    } 
  }

  public getUserInfo(isConnection: boolean = false): Observable<User> {
    return this.http.get<User>(`${this.URI}/info`,
        {
          params: {isConnection: isConnection}
        }).pipe(
      catchError((error) => {
        if (error?.error?.typeError === 'NEXTCLOUD') {
          this.errorService.setError("USER_INFO_NEXTCLOUD",
            [ "Votre compte est en cours d'activation", 
            "Merci de contacter un administrateur s'il n'est pas activé dans quelques heures."]);
          console.error("Nextcloud error : invalid token");
          return throwError(() => new Error('Utilisateur inexistant ou token invalide'));
        }
        if (error?.error?.typeError === 'DEPARTMENT') {
          this.errorService.setError("USER_INFO_DEPARTMENT",
            [ "Département est en cours d'activation", 
            "Merci de contacter un administrateur."]);
          console.error("Department error : department is not well configured");
          return throwError(() => new Error('Department is not well configured'));
        }
        if (error?.error?.typeError === 'INACTIVE') {
          this.errorService.setError("USER_INFO_INACTIVE",
            [ "Votre compte n'est pas actif", 
            "Merci de contacter un administrateur."]);
          console.error("User status is not active");
          return throwError(() => new Error('Utilisateur inexistant ou token invalide'));
        }
        return throwError(() => error);
      })
    );
  }
}
