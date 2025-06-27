// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Route } from '@angular/router';
import { FooterComponent } from './footer.component';

export const footerRoute: Route = {
  path: '',
  component: FooterComponent,
  outlet: 'footer'
};
