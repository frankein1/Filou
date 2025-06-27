// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { DocumentDto } from "src/app/shared/models/document-dto";

export interface SouvenirsByYearDto {
  year: number;
  souvenirsByMonth: SouvenirsByMonthDto[];
  age : number;
  ageInString : string;
}

export interface SouvenirsByMonthDto {
  month: number;
  souvenirs: DocumentDto[];
  dateMonth : string;
}