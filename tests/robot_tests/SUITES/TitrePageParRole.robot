# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation       Suite de tests relative à la fonctionnalité suivante : Tests de navigation différents profils :
...                 - Vérification des titres de page en fonction du profil utilisateur

Resource            ../KEYWORD/ase_pages.robot
Resource            ../DATA/ihm_sc2.robot
Resource            ../KEYWORD/Habitudes_vie.resource
Resource            ../KEYWORD/KeywordAccueil.resource
Resource             ../resources/Rest/RestKeyword.robot


Suite Setup         IHM Suite SetUp    ${a_ENV}    ${HEADLESS}


*** Variables ***
${a_ENV}        Dev    # Dev / Rcti
${PROXY}        False    # True / False
${BROWSER}      chromium    # chromium / ie


*** Test Cases ***
Tester Verification Texte Sur Portraits Pour Tous Les Profils
    [Documentation]    Vérifie les textes sur la page Portraits pour chaque profil utilisateur
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Enfant
    VAR   &{expected_titles}
    ...    accueil_link=Bonjour Louis,
    ...    profil_link=Mon profil
    ...    souvenirs_link=Souvenirs
    ...    documents_link=Documents
    ...    agenda_link=Agenda
    ...    repertoire_link=Mes contacts
    ...    notification_link=Notifications
    KC Login    ${KC_PROFIL_ENFANT_1}
    Vérification Du Titre De La Page Pour Profil
    ...    pages_and_titles=${expected_titles}
    ...    menu_navigation_links=${menu_navigation_links}
    [Teardown]    IHM Test Teardown

Tester Verification Texte Sur Portraits Pour Referent
    [Documentation]    Vérifie les textes sur la page Portraits pour chaque profil utilisateur
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Enfant
    VAR   &{expected_titles}
    ...    accueil_link=Bonjour Louis,
    ...    profil_link=Profil de Louis Durand_06
    ...    souvenirs_link=Souvenirs de Louis Durand_06
    ...    documents_link=Documents de Louis Durand_06
    ...    agenda_link=Agenda de Louis Durand_06
    ...    repertoire_link=Contacts de Louis Durand_06
    ...    notification_link=Notifications
    KC Login    ${KC_PROFIL_REFERENT_2}
    Ouvrir Page Accueil    (${page_accueil}[elements][button_espace])[1]
    Naviguer Vers Page    (${page_accueil}[elements][button_espace])[1]
    Accéder Espace Enfant    ${profil_enfant}[elements][espace_enfant_0]   nom_enfant=Louis
    Vérification Du Titre De La Page Pour Profil
    ...    pages_and_titles=${expected_titles}
    ...    menu_navigation_links=${menu_navigation_links}
    [Teardown]    IHM Test Teardown
