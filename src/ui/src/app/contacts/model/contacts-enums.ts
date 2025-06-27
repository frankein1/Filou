// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export enum FilterEnum {
    ALL = 'ALL',
    NEED = 'NEED',
    ASE = 'ASE',
    ADMINISTRATIVE = 'ADMINISTRATIVE',
    HEALTH = 'HEALTH',
    SCHOOLING = 'SCHOOLING',
    OTHER = 'OTHER',
    UTILS = 'UTILS'
}

export enum ContactCategoryEnum {
    ASE = 'ASE',
    ADMINISTRATIVE = 'ADMINISTRATIVE',
    HEALTH = 'HEALTH',
    SCHOOLING = 'SCHOOLING',
    OTHER = 'OTHER',
    UTILS = 'UTILS'
}

export enum NeedEntityTypeEnum {
    LINK = 'LINK',
    CONTACT = 'CONTACT'
}

export enum ContactTypeEnum {
    PERSON = 'PERSON',
    ENTITY = 'ENTITY'
}

export type ContactFunction = {
    category: ContactCategoryEnum;
    value: string;
};

export const ContactFunctionList: ContactFunction[] = [
    // HEALTH
    { category: ContactCategoryEnum.HEALTH, value: "ALLERGOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "ANESTHESIA_REANIMATION" },
    { category: ContactCategoryEnum.HEALTH, value: "CARDIOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "GENERAL_SURGERY" },
    { category: ContactCategoryEnum.HEALTH, value: "ORTHOPEDIC_SURGERY" },
    { category: ContactCategoryEnum.HEALTH, value: "PLASTIC_AND_AESTHETIC_SURGERY" },
    { category: ContactCategoryEnum.HEALTH, value: "PEDIATRIC_SURGERY" },
    { category: ContactCategoryEnum.HEALTH, value: "VASCULAR_SURGERY" },
    { category: ContactCategoryEnum.HEALTH, value: "DENTIST" },
    { category: ContactCategoryEnum.HEALTH, value: "DERMATOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "ENDOCRINOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "GASTROENTEROLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "GYNECOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "HEMATOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "INFECTIOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "PHYSIOTHERAPY" },
    { category: ContactCategoryEnum.HEALTH, value: "GENERAL_MEDICINE" },
    { category: ContactCategoryEnum.HEALTH, value: "SPORTS_MEDICINE" },
    { category: ContactCategoryEnum.HEALTH, value: "NEPHROLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "NEUROLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "ONCOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "OPHTHALMOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "SPEECH_THERAPY" },
    { category: ContactCategoryEnum.HEALTH, value: "ORTHODONTICS" },
    { category: ContactCategoryEnum.HEALTH, value: "ENT" }, // Oto-rhino-laryngologie
    { category: ContactCategoryEnum.HEALTH, value: "PEDIATRICS" },
    { category: ContactCategoryEnum.HEALTH, value: "PNEUMOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "CHILD_PSYCHIATRY" },
    { category: ContactCategoryEnum.HEALTH, value: "PSYCHIATRY" },
    { category: ContactCategoryEnum.HEALTH, value: "PSYCHOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "PSYCHOMOTOR_THERAPY" },
    { category: ContactCategoryEnum.HEALTH, value: "RADIOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "RHEUMATOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "STOMATOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "TRAUMATOLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "UROLOGY" },
    { category: ContactCategoryEnum.HEALTH, value: "OTHER_HEALTH" },

    // SCHOOLING
    { category: ContactCategoryEnum.SCHOOLING, value: "PRINCIPAL" },
    { category: ContactCategoryEnum.SCHOOLING, value: "DEPUTY" },
    { category: ContactCategoryEnum.SCHOOLING, value: "CPE" },
    { category: ContactCategoryEnum.SCHOOLING, value: "EDUCATION_ASSISTANT" },
    { category: ContactCategoryEnum.SCHOOLING, value: "TEACHER" },
    { category: ContactCategoryEnum.SCHOOLING, value: "ADMINISTRATIVE_STAFF" },
    { category: ContactCategoryEnum.SCHOOLING, value: "SCHOOL_SOCIAL_WORKER" },
    { category: ContactCategoryEnum.SCHOOLING, value: "SCHOOL_NURSE" },
    { category: ContactCategoryEnum.SCHOOLING, value: "SERVICE_AGENT" },
    { category: ContactCategoryEnum.SCHOOLING, value: "SCHOOL_HEALTH_STAFF" },
    { category: ContactCategoryEnum.SCHOOLING, value: "SCHOOL_PSYCHOLOGIST" },
    { category: ContactCategoryEnum.SCHOOLING, value: "REFERENCE_PERSON" },
    { category: ContactCategoryEnum.SCHOOLING, value: "OTHER_SCHOOL" },

    // ASE
    { category: ContactCategoryEnum.ASE, value: "ASE_REFERENT" },
    { category: ContactCategoryEnum.ASE, value: "FOSTER_CARE_PROVIDER" },
    { category: ContactCategoryEnum.ASE, value: "ASE_MANAGER" },
    { category: ContactCategoryEnum.ASE, value: "DEPARTMENTAL_DIRECTION" },
    { category: ContactCategoryEnum.ASE, value: "ADMINISTRATIVE_MANAGER" },
    { category: ContactCategoryEnum.ASE, value: "EDUCATOR" },
    { category: ContactCategoryEnum.ASE, value: "STRUCTURE_MANAGER" },

    // OTHER
    { category: ContactCategoryEnum.OTHER, value: "OTHER" },
    { category: ContactCategoryEnum.OTHER, value: "LEISURE_MANAGER" },

    //ADMINISTRATIVE
    { category: ContactCategoryEnum.ADMINISTRATIVE, value: "ADMINISTRATIVE_MANAGER" }
];
