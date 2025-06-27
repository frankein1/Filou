// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export interface EventDetail {
    category: string | null;
    comment: string | null;
    course: string | null;
    dateMessage: string | null;
    endDate: Date | null;
    establishment: string | null;
    eventId: number | null;
    eventName: string | null;
    link: string | null;
    place: string | null;
    required: boolean;
    schoolYear: string | null;
    startDate: Date | null;
    typeEvent: string | null;
    typeOfSupport: string | null;
    uniqueId: string | null;
    deletable: boolean;
    detailEvent: string |null;
    descriptionEvent: string | null;
  }

  export interface Procedure {
    typeEvent: string;
    details: EventDetail[];
  }
  
  export interface EventsByAge {
    age: number;
    details: EventDetail[];
    year: number
  }
  
  export interface ResponseModel {
    childId: string;
    eventsByAge: EventsByAge[];
    proceduresToCome: Procedure;
  }
  