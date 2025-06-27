// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {EnvService} from "../../shared/services/env.service";
import {LoggerService} from "../../shared/services/logger.service";
import {Observable} from "rxjs";
import {Notification} from "../modele/notification.dto";

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private readonly URI;

  constructor(
      private http: HttpClient,
      private env: EnvService,
      private loggerService : LoggerService) {
    this.URI = `${this.env.apiUrl}/notifications`;
  }

  /**
   * Récupère les notifications d'un utilisateur spécifique.
   * @param userId L'ID de l'utilisateur
   * @returns Observable contenant la liste des notifications
   */
  getNotificationsByUser(userId: number): Observable<Notification[]> {
    this.loggerService.debug("User id is " + userId);
    return this.http.get<Notification[]>(`${this.URI}/user/${userId}`);
  }

  /**
   * Récupère le nombre de notifications non lues pour un utilisateur donné.
   * @param userId ID de l'utilisateur
   * @returns Un Observable contenant le nombre de notifications non lues
   */
  getUnreadNotificationCount(userId: number): Observable<number> {
    return this.http.get<number>(`${this.URI}/user/${userId}/unread/count`);
  }

  /**
   * Marquer une notification comme vue
   * @param id L'ID de la notification
   * @returns Observable<void>
   */
  markAsSeen(id: number): Observable<void> {
    return this.http.put<void>(`${this.URI}/${id}/seen`, {});
  }

  markAllAsRead(userId: number): Observable<void> {
    return this.http.put<void>(`${this.URI}/${userId}/mark-all-seen`, {});
  }

}
