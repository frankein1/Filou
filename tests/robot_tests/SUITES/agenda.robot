# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation       Suite de tests relative à la fonctionnalité suivante : Tests de navigation différents profils :

Resource            ../KEYWORD/ase_pages.robot
Resource            ../DATA/ihm_sc2.robot
Resource            ../KEYWORD/KeywordAgenda.resource
Resource            ../KEYWORD/KeywordAccueil.resource

Suite Setup         IHM Suite SetUp    ${a_ENV}    ${HEADLESS}


*** Variables ***
${PROXY}        False    # True / False
${a_ENV}        Dev    # Dev / Rcti
${BROWSER}      chromium    # chromium / ie


*** Test Cases ***
Vérifier La Création De L'Evénement Avec Les Données 
    [Documentation]    Test de la création d'un événement avec des données mixtes
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_SUPERVISOR_5}
    Ouvrir Page Accueil    (${page_accueil}[elements][button_espace])[1]
    Naviguer Vers Page    (${page_accueil}[elements][button_espace])[1]
    Accéder Espace Enfant    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
    Accéder Espace Agenda
    Verification Libelles
    ...    ${TC_popup_ajouter_evenement_labels2}
    ...    List_Locators=${popup_ajouter_evenement}[elements]
    # Sélection date de début et extraction de ses composantes
    Click    (//input[@id='dateRange'])[1]
    ${date_debut}=    Sélectionner Date Avec Décalage    9
    ${jour_debut}    ${mois_debut}=    Extraire Jour Et Mois    ${date_debut}

    # Sélection date de fin
    Wait For Elements State    (//input[@id='dateRange'])[2]    visible
    Click    (//input[@id='dateRange'])[2]
    Click    (//input[@id='dateRange'])[2]
    Sélectionner Date Avec Décalage    9
    # Sélection des heures
    ${heure_début}=    Sélectionner Heure Automatique    event-start-time-picker    0    0
    ${heure_fin}=    Sélectionner Heure Automatique    event-end-date-time-picker    0    30
    # Remplissage et enregistrement
    Remplir Formulaire
    Bouton Enregistrer
    # Rechercher l'évènement créé en utilisant le jour et mois extraits
    Rechercher Et Cliquer Sur Reunion    ${jour_debut}    ${mois_debut}
    # Vérifier que l'évènement ouvert contient les bonnes informations
    Wait For Elements State    xpath=//div[@class='fc-event-title']    visible
    Verifier Informations Evenement
    ...    ${popup_evenement_details}[elements]
    ...    ${POPUP_EVENEMENT_INFORMATIONS}
    ...    ${heure_début}
    ...    ${heure_fin}
    Supprimer Evenement
    ...    ${jour_debut}
    ...    ${mois_debut}
    ...    id_popup_supprimer_evenement=${popup_evenement_details}[elements][bouton_confirmer]
    [Teardown]    IHM Test Teardown

    # Vérification des informations de l'événement

Créer Un Événement Avec Des Données Mixtes
    [Documentation]    Test de la création d'un événement avec des données mixtes
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_SUPERVISOR_5}
    Ouvrir Page Accueil    (${page_accueil}[elements][button_espace])[1]
    Naviguer Vers Page    (${page_accueil}[elements][button_espace])[1]
    Accéder Espace Enfant    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
    Accéder Espace Agenda
    Verification Libelles
    ...    ${TC_popup_ajouter_evenement_labels2}
    ...    List_Locators=${popup_ajouter_evenement}[elements]
    # Sélection date de début et extraction de ses composantes
    Click    (//input[@id='dateRange'])[1]
    ${date_debut}=    Sélectionner Date Avec Décalage    2
    ${jour_debut}    ${mois_debut}=    Extraire Jour Et Mois    ${date_debut}

    # Sélection date de fin
    Wait For Elements State    (//input[@id='dateRange'])[2]    visible
    Click    (//input[@id='dateRange'])[2]
    Click    (//input[@id='dateRange'])[2]
    Sélectionner Date Avec Décalage    2
    # Sélection des heures
    Sélectionner Heure Automatique    event-start-time-picker    0    0
    Sélectionner Heure Automatique    event-end-date-time-picker    0    30
    # Remplissage et enregistrement
    Remplir Formulaire
    Bouton Enregistrer
    # Rechercher l'évènement créé en utilisant le jour et mois extraits
    Rechercher Et Cliquer Sur Reunion    ${jour_debut}    ${mois_debut}
    # Vérifier que l'évènement ouvert contient les bonnes informations
    Wait For Elements State    xpath=//div[@class='fc-event-title']    visible
    Supprimer Evenement
    ...    ${jour_debut}
    ...    ${mois_debut}
    ...    id_popup_supprimer_evenement=${popup_evenement_details}[elements][bouton_confirmer]
    [Teardown]    IHM Test Teardown
