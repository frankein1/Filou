// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { PermissionGroup } from "./permission-dto";
import { Structure } from "./structure-dto";

export interface User {
  idUser? : number;
  childId?: number;
  numeroTelephone?: string;
  keycloakId?: string;
  nextcloudId?: string;
  nextcloudToken?: string;
  nextcloudTokenExpiresAt?: number;
  permissions?: Array<string>;
  permissionsGroups?: string[];
  actif?: boolean;
  profile?: Profile;
  departmentCode? : string;
  details?: DetailsUser;
  actorType?: string;
  structureType?: string;
  structureName?: string;
  structureId?: number;
  person?: Person;
  cguValidationDate?: Date;
  dateFirstConnection?: Date;
  structures? : Structure[];
}

export interface Person {
  firstAndLastName: string;
  lastName?: string;
  firstName?: string;
  email?: string;
  dateOfBirth: string;
  dateOfBirthString : string;
  relationShip: string;
  phone: string;
  mobilePhone: string;
  workPhone: string;
  principalAddress: string;
  city: string;
  postalCode: string;
  address: string;
  addressAdditionalDetails: string;
  addressAdditionalDetails2: string;
  additionalRecipientDetails: string;
}

export interface ChildLine {
  id : number;
  firstName : string;
  lastName : string;
  birthDate : string;
  childAssociation : boolean;
}
export interface Child {
  person : Person;
  childId : number;
  sourceDepartment : boolean;
  name: string;
}

export interface DetailsUser {
  dateModification: string;
  photo?: string;
  nomPhoto?: string;
}

export interface Role {
  code: string;
  libelle: string;
}

export interface Profile {
  code: string;
  label: string;
  visible : boolean;
  type: ProfileType;
}

export enum ProfileType {
  Professional = "PROFESSIONAL",
  Family = "FAMILY",
  Child = "CHILD"
}

export enum UserProfile {
  Referent = "REFERENT",
  FamilyAssistant = "FAMILY_ASSISTANT",
  Officer = "OFFICER",
  DepartmentManager = "DEPARTMENT_MANAGER",
  AdministrativeManager = "ADMINISTRATIVE_MANAGER",
  Educator = "EDUCATOR",
  Young = "YOUNG",
  YoungAdult = "YOUNG_ADULT",
  YoungTeen = "YOUNG_TEENAGER",
  Family = "FAMILY",
  ManagerStructure = "STRUCTURE_MANAGER"
}