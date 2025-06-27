// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export class Procedure {
    eventId: string;
    eventName: string;
    startDate: Date;
    endDate: Date;
    link: string;
    comment: string;
    category: string;
    required: boolean;
    typeEvent:string;
    dateMessage:string;
    uniqueId:string;
  
    constructor(proceduresResp: Procedure, typeEvent:string) {
      this.eventId = proceduresResp.eventId;
      this.eventName = proceduresResp.eventName;
      this.startDate = proceduresResp.startDate;
      this.endDate = proceduresResp.endDate;
      this.link = proceduresResp.link;
      this.comment = proceduresResp.comment;
      this.category = proceduresResp.category;
      this.required = proceduresResp.required;
      this.typeEvent = typeEvent;
      this.dateMessage = proceduresResp.dateMessage
      this.uniqueId = proceduresResp.uniqueId
    }
  }