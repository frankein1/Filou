// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export class AgendaEventDto {
    eventName: string;
    eventDescription: string;
    eventStartDate: DateDto;
    eventEndDate: DateDto;
    eventLocation: string;
    eventUrl: string;
    eventAttendees: AttendeeDto[];
    eventAllDay: boolean;
    eventCategories: string[];
    /**
     * 0 = frequency
     * 1 = interval
     * 2 = start date in millis
     * 3 = end date in millis
     */
    eventRepeatRules: string;
    eventRepeatRuleShowable: string;
    eventUID: string;
}

export class AttendeeDto{
    constructor(email: string, name: string) {
        this.email=email;
        this.name=name;
    }
    email: string;
    name: string;
}

export class DateDto {
    year: number;
    month: number;
    day: number;
    hour: number;
    minute: number;

    // Méthode pour créer un DateDto à partir d'une chaîne datetime-local
    static fromDateTimeString(dateTimeString: string): DateDto | null {
        if (!dateTimeString) return null;
        const dateDto = new DateDto();

        // Split par "T" pour séparer date et heure
        const [datePart, timePart] = dateTimeString.split('T');
        const [year, month, day] = datePart.split('-').map(Number);
            dateDto.year = year;
            dateDto.month = month;
            dateDto.day = day;
        if(dateTimeString.indexOf(':') !== -1){
            const [hour, minute] = timePart.split(':').map(Number);
            dateDto.hour = hour;
            dateDto.minute = minute;
        } else {
            dateDto.hour = 0;
            dateDto.minute = 0;
        }
        return dateDto;
    }

    static fromDate(date: Date): DateDto | null {
        if (!date) return null;
       return {
            year: date.getFullYear(),
            month: date.getMonth()+1,
            day: date.getDate(),
            hour: date.getHours(),
            minute: date.getMinutes(),
        }
    }
}

export class AgendaInfoDto {
    name: string;
    uri: string;
}

export class EditEventDto {
    event: AgendaEventDto;
    childId: string;

    eventName: string;
    eventId: string;
    mails: string;

    description: string;
}

export enum AgendaCategories{
    HEALTH= "HEALTH",
    VISIT = "VISIT",
    ASE = "ASE",
    ADMINISTRATIVE = "ADMINISTRATIVE",
    SCHOOLING = "SCHOOLING",
    OTHER = "OTHER"
}