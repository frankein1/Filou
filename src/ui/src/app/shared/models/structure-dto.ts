// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { StructureTypeEnum } from "./enums/structure-type.enum";

export class Structure {

  id: number;
  name: string;
  type: StructureTypeEnum;
  unitList : Structure[];
  parentStructureId: number;
  manageRight: boolean;

}
