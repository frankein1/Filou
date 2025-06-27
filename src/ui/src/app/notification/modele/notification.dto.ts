// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {TypeNotification} from "./notification-type.enum";

export interface Notification {
    notificationId?: number;
    message?: string;
    seen?: boolean;
    createdDate?: string;
    updatedDate?: string;
    childId?: number;
    answerFormId?: number;
    model? : NotificationModel;
}

export interface NotificationModel {
    type?: TypeNotification;
    subType?: string;
}