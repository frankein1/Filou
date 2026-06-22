// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Person, User } from "src/app/shared/models/user";

export interface Family {
    idFamily:number
    name?: string;
    person : Person;
    housingRight?: string;
    visitationRight?: string;
    user?: User;
    outingRight?: string;
    parentalAuthorityLabel?: string;
    parentalAuthority?: boolean;
    sourceDepartment?: boolean;
    lastEditDate?: string;
    deceasedDateString?: string;
    relationShip? : string;
    relationDescription? : string;
    childId?: number;
}

export interface Identity {
    childId: number;
    firstName: string;
    lastName: string;
    dateOfBirth: string;
    dateOfBirthFormatted: string;
    age: string;
    placeOfBirth: string;
    phone: string;
    email: string;
    families: Family[];
    department: string;
}

export interface Portrait {
    myCaratere: MycaratereDto;
    caratereChild: CaratereChildDto;
    centerOfInterest: CenterOfInterestDto;
}

export interface MycaratereDto {
    traitsDeCaractere: string;
    relationAvecLesAutres: string;
    communicationAvecLesAutres: string;
    lastEdit?: string;
}

export interface CaratereChildDto {
    traitsDeCaractere: string;
    comportementAvecLesAutres: string;
    communicationAvecLesAutres: string;
    peurs: string;
    situationsProblematique: string;
    situationsApaisantes: string;
    lastEdit?: string;
}

export interface CenterOfInterestDto {
    couleurPreferee: string;
    animalPrefere: string;
    ceQuilAdoreManger: string[];
    ceQuilNaimePasManger: string[];
    musiquesOuArtistesPreferes: string[];
    seriesOuFilmsPreferes: string[];
    livresOuBandesDessineesPreferes: string[];
    passeTemps: string[];
    lastEdit?: string;
}