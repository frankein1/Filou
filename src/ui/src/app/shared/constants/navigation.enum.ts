// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export enum NavigationEnum {
    ROOT=('/'),
    CGU=('validation-cgu'),
    HOME=('/accueil'),

    ADMIN=('/admin'),
    ADMIN_PERMISSIONS=('/admin/permissions'),
    ADMIN_CHILDREN=('/admin/enfants'),

    PROFILE=('/profil'),
    PROFILE_PARCOURS=('/profil/parcours'),
    PROFILE_ID=('/profil/fiche-identite'),
    PROFIL_FAMILY=('/profil/famille'),
    PROFIL_PERSONNALITY=('/profil/personnalite'),
    PROIFLE_HABIT=('/profil/habitudes'),

    AUTONOMY=('/autonomie'),
    AUTONOMY_INTRO=('/autonomie/questionnaire/intro'),
    AUTONOMY_LIST_ANSWERS=('/autonomie/liste-reponses'),
    AUTONOMY_WATCH=('/autonomie/voir'),
    AUTONOMY_CHILD_LIST=('/autonomie/liste-enfant'),
    AUTONOMY_ANSWERS=('/autonomie/questionnaire/reponse'),
    AUTONOMY_RECAP=('/autonomie/questionnaire/recapitulatif'),

    SOUVENIRS=('/souvenirs'),
    SOUVENIRS_LIST=('/souvenirs/souvenir-list'),
    SOUVENIRS_ALBUM_DETAILS=('/souvenirs/album-detail'),
    SOUVENIRS_DETAILS=('/souvenirs/souvenir-detail'),
    SOUVENIRS_ALBUM_LIST=("/souvenirs/album-list"),

    DOCUMENT=('/document'),
    CHILD=('/enfants'),
    AGENDA=('/agenda'),

    CONTACTS=('/contacts'),
    CONTACTS_ALL=('/contacts/tous'),
    CONTACTS_NEED=('/contacts/besoins'),
    CONTACTS_ASE=('/contacts/contacts-ase'),
    CONTACTS_ADMIN=('/contacts/contacts-administratif'),
    CONTACTS_HEALTH=('/contacts/contacts-sante'),
    CONTACTS_SCHOOL=('/contacts/contacts-scolarite'),
    CONTACTS_USEFULL=('/contacts/contacts-utiles'),
    CONTACTS_OTHER=('/contacts/autres'),

    PERMISSIONS=('/permissions'),
    NOTIFICATION=('/notification'),

    ORGANISATION=('/organisation'),
    ORGANISATION_SERVICE=('/organisation/service'),
    ORGANISATION_STRUCTURE=('/organisation/structure'),
    ORGANISATION_SELECTION=('/organisation/selection'),
    ORGANISATION_STRUCTURE_ENCADRENTS=('/organisation/structure/list-encadrents'),
    ORGANISATION_ASSIST_FAMILY=('/organisation/service/list-assist-fami'),
    ERROR=('/error')
}