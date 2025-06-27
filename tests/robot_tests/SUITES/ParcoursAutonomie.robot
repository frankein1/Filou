# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

# *** Settings ***
# Documentation       Suite de tests relative à la fonctionnalité suivante : Tests de navigation différents profils :
# ...                 - Admin Manager
# ...                 - Referent

# Resource            ../KEYWORD/ase_pages.robot
# Resource            ../DATA/DataAutonomie.robot
# Resource            ../KEYWORD/KeywordAccueil.resource

# Suite Setup         IHM Suite SetUp    ${a_ENV}    ${HEADLESS}


# *** Variables ***
# ${a_ENV}        Dev    # Dev / Rcti
# ${PROXY}        False    # True / False
# ${BROWSER}      chromium    # chromium / ie


# *** Test Cases ***
# Test Autonomie
#     [Documentation]    Vérifie les textes sur la page Autonomie pour chaque profil utilisateur
#     [Setup]    IHM Test SetUp    ${a_ENV}
#     Comment    Page de connexion / profil Enfant
#     KC Login    ${KC_profil_referent_2}
#     # ${locator}=    ReturnID    ${page_accueil}[elements][button_espace]    2
#     # Click    ${locator}
#     Wait For Elements State    id=menu-autonomy-text    visible    2s
#     Click    id=menu-autonomy-text
#     Wait For Page To Be Loaded
#     Sleep    2s
#     Wait For Elements State    id=send-form    enabled    2s
#     Sleep    2s
#     Click    id=send-form
#     Wait For Page To Be Loaded
#     Wait For Elements State    id=searchEventInvitation    visible
#     Click    id=searchEventInvitation
#     Type Text    id=searchEventInvitation    Sophie
#     Click    (//li[normalize-space()='Sophie Lefevre_06'])[1]
#     Select Options By    id=purposeId    value    Entretien des 16 ans
#     Click    " Mon projet d’insertion professionnelle "
#     Click    id=btnSave

# Remplir Autonomie 
#     [Documentation]    Vérifie les textes sur la page Autonomie pour chaque profil utilisateur
#     [Setup]    IHM Test SetUp    ${a_ENV}
#     Comment    Page de connexion / profil Enfant
#     KC Login    ${jeune}
#     Wait For Elements State    id=menu-autonomy-text    visible    2s
#     Click    id=menu-autonomy-text
#     Click    //a[@id='form-status-3']//div[contains(text(),'Continuer')]
#     Click    //a[@id='submit-continue']

