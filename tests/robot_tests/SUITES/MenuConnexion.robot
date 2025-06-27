# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation       Suite de tests relative à la fonctionnalité suivante : Tests de navigation différents profils :

Resource            ../KEYWORD/ase_pages.robot
Resource            ../DATA/ihm_sc2.robot
Resource            ../KEYWORD/Habitudes_vie.resource
Resource            ../KEYWORD/KeywordAccueil.resource

Suite Setup         IHM Suite SetUp    ${a_ENV}    ${HEADLESS}


*** Variables ***
${a_ENV}                        Dev    # Dev / Rcti
${PROXY}                        False    # True / False
${BROWSER}                      chromium    # chromium / ie
${MENU_SELECTOR}                id=menu-list
@{MENU_ITEMS_JEUNE}             Accueil    Profil    Souvenirs    Documents    Agenda    Notification    Répertoire
@{MENU_ITEMS_PARENT}
...                             Accueil
...                             Profil parent
...                             Souvenirs
...                             Documents
...                             Agenda
...                             Contacts
...                             Paramètres
...                             Aide
...                             Déconnexion
@{MENU_ITEMS_REFERENT}          Enfants    Droits    Autonomie    Notification
@{MENU_ITEMS_FAMILLE}           Enfants    Autonomie    Notification
@{MENU_ITEMS_TUTEUR}            Enfants    Autonomie    Notification
@{MENU_ITEMS_DEPT_MANAGER}      Enfants    Notification
@{MENU_ITEMS_REFERENT_2}        Accueil    Profil    Souvenirs    Documents    Agenda    Répertoire
@{MENU_ITEMS_DEPT_MANAGER_2}    Accueil    Profil


*** Test Cases ***
Tester Verification Texte Sur Portraits Pour Tous Les Profils
    [Documentation]    Vérifie les textes sur la page Portraits pour chaque profil utilisateur
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Enfant
    KC Login    ${KC_PROFIL_ENFANT_1}
    Ouvrir Page Accueil    ${profil_enfant}[elements][espace_enfant_0]
    KeywordAccueil.Vérifier Profil Enfant    ${TC1_PROFIL_ENFANT_TEXTES}
    Verifier Elements Menu    @{MENU_ITEMS_JEUNE}
    [Teardown]    IHM Test Teardown

Test Menu referent
    [Setup]    IHM Test SetUp    ${a_ENV}
    KC Login    ${KC_PROFIL_REFERENT_2}
    Verifier Elements Menu    @{MENU_ITEMS_REFERENT}
    Ouvrir Page Accueil    (${page_accueil}[elements][button_espace])[1]
    Vérifier Nombre Boutons    7
    Naviguer Vers Page    (${page_accueil}[elements][button_espace])[1]
    Accéder Espace Enfant    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
    # Page Accueil    Referent    ${locator}    ${locator}    7    None    ${None}
    Verifier Elements Menu    @{MENU_ITEMS_REFERENT_2}
    [Teardown]    IHM Test Teardown

Test Menu Famille
    [Setup]    IHM Test SetUp    ${a_ENV}
    KC Login    ${KC_PROFIL_FAMILY_3}
    Verifier Elements Menu    @{MENU_ITEMS_FAMILLE}
    Ouvrir Page Accueil    (${page_accueil}[elements][button_espace])[1]
    Vérifier Nombre Boutons    4
    Naviguer Vers Page    (${page_accueil}[elements][button_espace])[1]
    Accéder Espace Enfant    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
    Verifier Elements Menu    @{MENU_ITEMS_REFERENT_2}
    [Teardown]    IHM Test Teardown

Test Menu Tuteur
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_EDUCATOR_4}
    Verifier Elements Menu    @{MENU_ITEMS_TUTEUR}
    Ouvrir Page Accueil    (${page_accueil}[elements][button_espace])[1]
    Vérifier Nombre Boutons    2
    Naviguer Vers Page    (${page_accueil}[elements][button_espace])[1]
    Accéder Espace Enfant    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
    Verifier Elements Menu    @{MENU_ITEMS_REFERENT_2}
    [Teardown]    IHM Test Teardown

Test Menu Educateur
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_SUPERVISOR_5}
    Verifier Elements Menu    @{MENU_ITEMS_TUTEUR}
    Ouvrir Page Accueil    (${page_accueil}[elements][button_espace])[1]
    Vérifier Nombre Boutons    3
    Naviguer Vers Page    (${page_accueil}[elements][button_espace])[1]
    Accéder Espace Enfant    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
    Verifier Elements Menu    @{MENU_ITEMS_REFERENT_2}
    [Teardown]    IHM Test Teardown

Test Menu Departement Manager
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_DEPT_MANAGER_6}
    Verifier Elements Menu    @{MENU_ITEMS_DEPT_MANAGER}
    &{None}=    Create Dictionary
    Wait For Elements State    ${page_accueil}[elements][prev_page]    visible
    &{data_to_check}=    Create Dictionary    ville=Nice    referent=Alice Lemoine
    Vérifier Données Après Recherche TEST    Louis    ${data_to_check}
    Naviguer Vers Page    ${page_accueil}[elements][lien_enfant_0]
    Accéder Espace Enfant    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
    Verifier Elements Menu    @{MENU_ITEMS_DEPT_MANAGER_2}
    [Teardown]    IHM Test Teardown

Test Menu Officier
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_OFFICER_7}
    Verifier Elements Menu    @{MENU_ITEMS_TUTEUR}
    &{None}=    Create Dictionary
    Wait For Elements State    ${page_accueil}[elements][prev_page]    visible
    Page Accueil
    ...    Officer
    ...    ${page_accueil}[elements][lien_enfant_0]
    ...    ${profil_enfant}[elements][espace_enfant_0]
    ...    ${None}
    ...    ${None}
    ...    ${None}
    Verifier Elements Menu    @{MENU_ITEMS_REFERENT_2}
    [Teardown]    IHM Test Teardown

Test Menu Assistant
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_ASSISTANT_8}
    Verifier Elements Menu    @{MENU_ITEMS_TUTEUR}
    &{None}=    Create Dictionary
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}=    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Anaïs
    Page Accueil    Family_Assistant    ${locator}    ${locator}    1    None    ${None}
    Verifier Elements Menu    @{MENU_ITEMS_REFERENT_2}
    [Teardown]    IHM Test Teardown

Test Educateur Habitudes
    [Setup]    IHM Test SetUp    ${a_ENV}
    Comment    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_SUPERVISOR_5}
    Verifier Elements Menu    @{MENU_ITEMS_TUTEUR}
    &{None}=    Create Dictionary
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}=    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
    Page Accueil    Supervisor    ${locator}    ${locator}    3    None    ${None}
    # VAR    &{sections}
    # ...    caractere=${locators_caractere}
    # ...    sommeil=${sommeil_values}
    # ...    hygiene=${hygiene_values}
    # ...    repas=${repas_values}
    Navigate To Habitudes De Vie
    Modify Caractere Enfant Section    ${LOCATORS_CARACTERE}
    Modify Sommeil Section    ${SOMMEIL_VALUES}
    Modify Hygiene Section    ${HYGIENE_VALUES}
    Modify Repas Section    ${REPAS_VALUES}
    Verification Text By TextValue    ${HABITUDES_VIE_VALUES}    ${habitudes_vie_locators}[elements]
    ClearAllInputs
    [Teardown]    IHM Test Teardown



*** Keywords ***
Verifier Elements Menu
    [Documentation]    Vérifie que les éléments du menu correspondent exactement à la liste fournie
    [Arguments]    @{expected_items}

    # Récupérer tous les éléments du menu
    ${menu_items}=    Browser.Get Elements    //ul[@id='menu-list']/li/a//span[contains(@id, '-text')]
    ${actual_items}=    Create List

    # Collecter les textes des éléments de menu
    FOR    ${item}    IN    @{menu_items}
        ${text}=    Browser.Get Text    ${item}
        Append To List    ${actual_items}    ${text}
    END

    # Vérifier les éléments attendus
    FOR    ${expected}    IN    @{expected_items}
        ${is_present}=    Run Keyword And Return Status
        ...    List Should Contain Value    ${actual_items}    ${expected}    ignore_case=True
        IF    not ${is_present}
            Fail    L'élément attendu "${expected}" n'est pas présent dans le menu.
        END
    END

    # Vérifier qu'il n'y a pas d'éléments supplémentaires
    ${expected_count}=    Get Length    ${expected_items}
    ${actual_count}=    Get Length    ${actual_items}

    IF    ${actual_count} > ${expected_count}
        # Trouver et signaler les éléments supplémentaires
        ${extra_elements}=    Create List
        FOR    ${actual}    IN    @{actual_items}
            ${is_expected}=    Run Keyword And Return Status
            ...    List Should Contain Value    ${expected_items}    ${actual}    ignore_case=True
            IF    not ${is_expected}
                Append To List    ${extra_elements}    ${actual}
            END
        END
        Fail    Éléments supplémentaires non attendus trouvés dans le menu: ${extra_elements}
    END
