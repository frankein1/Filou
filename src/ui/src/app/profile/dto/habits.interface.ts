// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Hygiene } from "./hygiene.interface";
import { Meal } from "./meal.interface";
import { Sleep } from "./sleep.interface";

export interface Habits {
    
    childId: number;
    sleep: Sleep;
    hygiene: Hygiene;
    meal: Meal;
}