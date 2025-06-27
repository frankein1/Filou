// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { RouterModule, Routes } from '@angular/router';
import { environment } from '../environments/environment';

const routes: Routes = [
  {
    path: '**',
    redirectTo: '/error',
    pathMatch: 'full'
  }
];

export const routing
  = RouterModule.forRoot(routes, {
    useHash: true,
    initialNavigation: 'disabled',
    enableTracing: environment.ENV === 'development'
  }
  );
