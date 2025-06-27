// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Route } from '@angular/router';

import { LeftMenuComponent } from './left-menu.component';

export const headerRoute: Route = {
    path: '',
    component: LeftMenuComponent,
    outlet: 'left-menu'
};
