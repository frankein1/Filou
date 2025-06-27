// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from 'src/security/service/auth-guard.service';
import { MainComponent, footerRoute } from './layouts';
import { HomeComponent } from './accueil/home.component';
import { ChildSelectedGuard } from 'src/security/service/child-selected-guard.service';
import { ProfessionalGuard } from 'src/security/service/professsional-guard.service';
import { PermissionComponent } from './permission/permission.component';
import { LegalMentionsComponent } from './layouts/legal-mentions/legal-mentions.component';
import { PermissionGuard } from 'src/security/service/permission-guard.service';
import { RedirectionGuard } from 'src/security/service/redirection-guard.service';
import { RedirectComponent } from 'src/boot/redirect.component';

const routes: Routes = [
  {
    path: 'error',
    loadChildren: () => import('./layouts/error/error.module').then(m => m.ErrorModule)
  },
  footerRoute,
  {
    path: '',
    component: MainComponent,
    children: [
      {
        path: '',
        canActivate: [AuthGuard, RedirectionGuard],
        pathMatch: 'full',
        component: RedirectComponent,
        runGuardsAndResolvers: 'always'
      },
      {
        path: 'accueil',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'CHILD_HOME' },
        runGuardsAndResolvers: 'always',
        component: HomeComponent,
        loadChildren: () => import('./accueil/home.module').then(m => m.HomeModule)
      },
      {
        path: 'document',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'DOCUMENT' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./document/document.module').then(m => m.DocumentModule)
      },
      {
        path: 'profil',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'CHILD_PROFILE' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./profile/module/profile.module').then(m => m.ProfileModule)
      },
      {
        path: 'agenda',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'AGENDA' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./agenda/agenda.module').then(m => m.AgendaModule)
      },
      {
        path: 'notification',
        canActivate: [PermissionGuard],
        data: { permission: 'NOTIFICATIONS' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./notification/notification.module').then(m => m.NotificationModule)
      },
      {
        path: 'autonomie',
        canActivate: [AuthGuard],
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./autonomie/module/autonomie.module').then(m => m.AutonomieModule)
      },
      {
        path: 'contacts',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'CONTACTS' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./contacts/module/contacts.module').then(m => m.ContactsModule)
      },
      {
        path: 'souvenirs',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'SOUVENIR' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./souvenir/module/souvenir.module').then(m => m.SouvenirModule)
      },
      {
        path: 'permissions',
        canActivate: [PermissionGuard],
        data: { permission: 'PERMISSIONS' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./permission/permission.module').then(m => m.PermissionModule),
        component: PermissionComponent
      },
      {
        path: 'admin',
        canActivate: [PermissionGuard],
        data: { permission: 'ADMIN' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./admin/module/admin.module').then(m => m.AdminModule),
      },
      {
        path: 'enfants',
        canActivate: [PermissionGuard, ProfessionalGuard],
        data: { permission: 'CHILD_LIST' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./child/module/child.module').then(m => m.ChildModule)
      },
      {
        path: 'organisation',
        canActivate: [PermissionGuard],
        data: { permission: 'STRUCTURE' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./organisation/module/organisation.module').then(m => m.OrganisationModule)
      },
      {
        path: 'mentions-legales',
        runGuardsAndResolvers: 'always',
        component: LegalMentionsComponent,
        loadChildren: () => import('./layouts/legal-mentions/module/legal-mentions.module').then(m => m.LegalMentionsModule)
      },
      {
        path: 'validation-cgu',
        loadChildren: () => import('./validation-cgu/module/validation-cgu.module').then(m => m.ValidationCguModule)
      },
      // otherwise redirect to home
      { path: '**', redirectTo: '/error' }
    ]
  }
];

@NgModule({
  imports: [
    RouterModule.forRoot(routes)
  ],
  exports: [RouterModule]
})


export class AppRoutingModule { }
