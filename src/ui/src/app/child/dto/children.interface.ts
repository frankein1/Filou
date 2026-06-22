// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { FamilyAssistEduc } from "../dto/familyAssistEduc.interface";
import { OfficerDirectionDept } from "../dto/officerDirectionDept.interface";
import { ChildReferent } from "../dto/referent.interface";

export interface ChildrenData {
referent: ChildReferent[];
familyAssistEduc: FamilyAssistEduc[];
officerDirectionDept: OfficerDirectionDept[];
totalElements: number;
}