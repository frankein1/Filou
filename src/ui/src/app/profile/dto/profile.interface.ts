// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Identity, Portrait} from './identity.interface';
import { Health } from './health.interface';
import { Education } from './education.interface';
import { Hobbies } from './hobbies.interface';
import { SchoolClasses } from './school-classes.interface';
import { SchoolProfessions } from './school-professions.interface';

export interface ProfileData {
  identity?: Identity;
  portrait?: Portrait;
  health?: Health;
  educations?: Education[];
  hobbies?: Hobbies[];
  schoolClasses?: SchoolClasses;
  schoolProfessions?: SchoolProfessions;
  lastEditEducations?: string;
  lastEditHobbies?: string;
}