// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Child, Profile } from '../../shared/models/user';
export class ProfessionalStructureDto {

  structureId: number;
  structureName?: string;
  professionalId?: number;
  professionalFirstName?: string;
  professionalLastName?: string;
  professionalEmail?: string;
  droitsGestion?: boolean;
  children? : Child[];
  profileCode? : string;
  profileLabel? : string;
  sourceDepartment? : boolean;
  userId?: number;
  city? : string;
}

export class ProfessionalStructureResponse {
  content: ProfessionalStructureDto[];
  totalPages: number;
  totalElements: number;
}

export class CreateProfessionalResponse {
  professional: ProfessionalStructureDto;
  error: boolean;
  message : string;
}