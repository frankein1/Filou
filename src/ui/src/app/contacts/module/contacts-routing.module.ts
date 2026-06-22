// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { Router, RouterModule, Routes } from '@angular/router';
import { AllContactsComponent } from '../component/allContacts/all-contacts.component';
import { ContactsComponent } from '../contacts.component';
import { SecurityService } from 'src/security/service/oauth-security.service';
import { ProfileType, User } from 'src/app/shared/models/user';
import { ChildService } from 'src/app/child/service/child.service';

const routes: Routes = [
  {
    path: '',
    component: ContactsComponent,
    children: [
      { path: '', redirectTo: 'tous', pathMatch: 'full' }, // Redirection par défaut
      { path: 'tous', component: AllContactsComponent },
      { path: 'contacts-ase', component: AllContactsComponent },
      { path: 'contacts-scolarite', component: AllContactsComponent },
      { path: 'contacts-sante', component: AllContactsComponent },
      { path: 'contacts-utiles', component: AllContactsComponent },
      { path: 'contacts-administratif', component: AllContactsComponent },
      { path: 'autres', component: AllContactsComponent },
      { path: 'besoins', component: AllContactsComponent } // TODO : Changer le composant pour cette option
    ],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class ContactsRoutingModule {

  constructor(private router: Router,
    private securityService: SecurityService,
    private childService: ChildService
  ) {

    this.initInfosUser();
    this.setDefaultRedirect();
  }

  user: User;

  initInfosUser() {
    this.user = this.securityService.getConnectedUser();
  }

  isAChild(): boolean {
    return this.childService.isRoleChild(this.user);
  }

  private setDefaultRedirect(): void {
    const defaultPath = this.isAChild() ? 'besoins' : 'tous';

    const defaultRoute = routes[0].children?.find((route) => route.path === '');
    if (defaultRoute) {
      defaultRoute.redirectTo = defaultPath;
    }
  }
}
