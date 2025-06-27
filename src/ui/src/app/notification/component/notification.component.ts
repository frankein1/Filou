// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit} from '@angular/core';
import {NotificationService} from "../service/notification.service";
import {AuthentificationService, UtilsService} from "../../shared";
import {Notification} from "../modele/notification.dto";
import {Router} from "@angular/router";
import {TypeNotification} from "../modele/notification-type.enum";
import {ChildService} from "../../child/service/child.service";
import {UserService} from "../../shared/services/userService";
import {SecurityService} from "../../../security/service/oauth-security.service";
import {NavigationEnum} from "../../shared/constants/navigation.enum";
import {NavigationService} from "../../shared/services/navigation.service";

@Component({
  selector: 'app-notification',
  templateUrl: './notification.component.html',
  styleUrl: './notification.component.scss'
})
export class NotificationComponent implements OnInit{
  notifications: Notification[] = [];
  userId ;
  groupedNotifications: { [key: string]: Notification[] } = {};
  selectedNotification: Notification | null = null;
  constructor(private notificationService: NotificationService,
              private navigationService: NavigationService,
              private utilsService: UtilsService,
              private childService: ChildService,
              private userService: UserService,
              private securityService: SecurityService,
              private authentificationService :AuthentificationService) {}

  ngOnInit(): void {
    this.loadNotifications();
  }
  selectNotification(notification: Notification): void {
    this.selectedNotification = notification;
    this.markNotificationAsSeen(notification.notificationId)
    if(notification.childId){
      this.childService.setSelectedChildId(notification.childId);
    }
    this.utilsService.showSpinner();
    this.securityService.reloadUser().subscribe({
      next: (user) => {
        this.userService.publishUser();
        this.utilsService.hideSpinner();
        if(notification.model.type === TypeNotification.AGENDA){
          this.showCalendar();
        }else{
          this.showAutonomie();
        }
      }, error: () => {
        this.childService.clearChildId();
        this.utilsService.hideSpinner();
      }
    });
  }
  loadNotifications(): void {
    this.authentificationService.getCurrentUser().subscribe(value => {
    this.userId = value.idUser
    this.notificationService.getNotificationsByUser(this.userId).subscribe({
      next: (data) => {
        this.notifications = data;
        this.groupNotificationsByDate();
      },
      error: (err) => {
        console.error('Erreur lors de la récupération des notifications:', err);
      },
    });
  })
}

  markNotificationAsSeen(notificationId: number): void {
    this.notificationService.markAsSeen(notificationId).subscribe(() => {
      this.loadNotifications();
    });
  }

  groupNotificationsByDate() {
    this.groupedNotifications = this.notifications.reduce<{ [key: string]: Notification[] }>((acc, notification) => {
      const createdDate = new Date(notification.createdDate);
      const today = new Date();
      const yesterday = new Date(today);
      yesterday.setDate(today.getDate() - 1);

      let dateKey: string;
      if (createdDate.toDateString() === today.toDateString()) {
        dateKey = "Aujourd'hui";
      } else if (createdDate.toDateString() === yesterday.toDateString()) {
        dateKey = "Hier";
      } else {
        dateKey = "Autres notifications";
      }

      if (!acc[dateKey]) {
        acc[dateKey] = [];
      }

      acc[dateKey].push(notification);
      return acc;
    }, {});

    // Trier les notifications dans chaque groupe (du plus récent au plus ancien)
    Object.keys(this.groupedNotifications).forEach(key => {
      this.groupedNotifications[key].sort((a, b) =>
          new Date(b.createdDate).getTime() - new Date(a.createdDate).getTime()
      );
    });
  }


  markAllAsRead() {
    this.notificationService.markAllAsRead(this.userId).subscribe({
      next: () => {
        this.loadNotifications();
      },
      error: (err) => console.error("Erreur lors de la mise à jour des notifications", err)
    });
  }

  showCalendar() {
    this.navigationService.relativeNavigateTo(NavigationEnum.AGENDA);
  }

  showAutonomie() {
    this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY);
  }

}
