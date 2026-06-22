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
import { ResourceComponent } from './resource/resource.component';

const routes: Routes = [
  {
    path: 'error',
    title: 'Erreur',
    loadChildren: () => import('./layouts/error/error.module').then(m => m.ErrorModule)
  },
  {
    path: 'login',
    redirectTo: ''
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
        title: 'Accueil',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'CHILD_HOME' },
        runGuardsAndResolvers: 'always',
        component: HomeComponent,
        loadChildren: () => import('./accueil/home.module').then(m => m.HomeModule)
      },
      {
        path: 'document',
        title: 'Documents',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'DOCUMENT' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./document/document.module').then(m => m.DocumentModule)
      },
      {
        path: 'profil',
        title: 'Profil',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'CHILD_PROFILE' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./profile/module/profile.module').then(m => m.ProfileModule)
      },
      {
        path: 'agenda',
        title: 'Agenda',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'AGENDA' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./agenda/agenda.module').then(m => m.AgendaModule)
      },
      {
        path: 'notification',
        title: 'Notifications',
        canActivate: [PermissionGuard],
        data: { permission: 'NOTIFICATIONS' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./notification/notification.module').then(m => m.NotificationModule)
      },
      {
        path: 'autonomie',
        title: 'Autonomie',
        canActivate: [AuthGuard],
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./autonomie/module/autonomie.module').then(m => m.AutonomieModule)
      },
      {
        path: 'contacts',
        title: 'Contacts',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'CONTACTS' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./contacts/module/contacts.module').then(m => m.ContactsModule)
      },
      {
        path: 'souvenirs',
        title: 'Souvenirs',
        canActivate: [PermissionGuard, ChildSelectedGuard],
        data: { permission: 'SOUVENIR' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./souvenir/module/souvenir.module').then(m => m.SouvenirModule)
      },
      {
        path: 'permissions',
        title: 'Permissions',
        canActivate: [PermissionGuard],
        data: { permission: 'PERMISSIONS' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./permission/permission.module').then(m => m.PermissionModule),
        component: PermissionComponent
      },
      {
        path: 'admin',
        title: 'Administration',
        canActivate: [PermissionGuard],
        data: { permission: 'ADMIN' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./admin/module/admin.module').then(m => m.AdminModule),
      },
      {
        path: 'enfants',
        title: 'Enfants',
        canActivate: [PermissionGuard, ProfessionalGuard],
        data: { permission: 'CHILD_LIST' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./child/module/child.module').then(m => m.ChildModule)
      },
      {
        path: 'structure',
        title: 'Structure',
        canActivate: [PermissionGuard],
        data: { permission: 'STRUCTURE' },
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./structure/module/structure.module').then(m => m.OrganisationModule)
      },
      {
        path: 'mentions-legales',
        title: 'Mentions Légales',
        runGuardsAndResolvers: 'always',
        loadChildren: () => import('./layouts/legal-mentions/module/legal-mentions.module').then(m => m.LegalMentionsModule)
      },
       {
        path: 'ressources',
        title: 'Ressources',
        runGuardsAndResolvers: 'always',
        component: ResourceComponent,
        loadChildren: () => import('./resource/resource.module').then(m => m.ResourceModule)
      },
      {
        path: 'validation-cgu',
        title: 'Validation CGU',
        loadChildren: () => import('./validation-cgu/module/validation-cgu.module').then(m => m.ValidationCguModule)
      },
      // otherwise redirect to home
      { path: '**', redirectTo: '/' }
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
