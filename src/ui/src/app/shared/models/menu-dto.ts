// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {NavigationEnum} from "../constants/navigation.enum";

export class MenuEntryDto {
  code: string
  label: string;
  icon: string;
  route: NavigationEnum;
  permissionGroup?: string;
  hover? : boolean;
  needChildSelected?: boolean;
  type?: string;
  alwaysShow?: boolean = false
}

export interface DropdownEntryDto {
  id: string;
  route: NavigationEnum;
  label: string;
  permissions: string[];
  category?: string;
}