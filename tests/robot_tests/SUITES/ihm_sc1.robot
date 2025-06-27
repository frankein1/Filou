# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation       Suite de tests relative à la fonctionnalité suivante : Tests de navigation différents profils :
...                 - Admin Manager
...                 - Referent

Resource            ../KEYWORD/ase_pages.robot
Resource            ../DATA/ihm_sc1.robot

Suite Setup         IHM Suite SetUp    ${a_ENV}    ${HEADLESS}


*** Variables ***
${a_ENV}        Dev    # Dev / Rcti
${PROXY}        False    # True / False
${BROWSER}      chromium    # chromium / ie


*** Test Cases ***
TC1-Profil Admin Manager
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil ADMINISTRATIVE_MANAGER \ : Gest. Admin.
    ...    - (PRO avec profil ID = 5)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_ADMIN_MANAGER_1}
    #    Page Accueil
    &{None}    Create Dictionary
    #    Page Accueil    AdminManager    ${page_accueil}[elements][espace_enfant_3A]    ${profil_enfant}[elements][espace_enfant_1]    20    None    ${None}
    Wait For Elements State    ${page_accueil}[elements][prev_page]    visible
    Page Accueil
    ...    AdminManager
    ...    ${page_accueil}[elements][lien_enfant_0]
    ...    ${profil_enfant}[elements][espace_enfant_0]
    ...    ${None}
    ...    ${None}
    ...    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Aller sur espace enfant
    # Wait For Elements State    ${page_accueil}[elements][espace_enfant_0]    enabled
    # Click    ${page_accueil}[elements][espace_enfant_0]
    #    Page Fiche Identite AVEC passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    AdminManager    Sante    Scolarite    Loisirs    ${TC1_FICHE_IDENTITE_TEXTES}
    #    Se positionner sur la partie Sante
    Click    ${fiche_identite}[elements][sante]
    #    Affichage de la PopUp Sante
    Popup Sante
    ...    AdminManager
    ...    Dermatologie
    ...    ${TC1_POPUP_SANTE_TAB1}
    ...    ${TC1_POPUP_SANTE_LIST_TAB1}
    ...    ${TC1_POPUP_SANTE_TAB2}
    ...    ${TC1_POPUP_SANTE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_sante}[elements][modifier]
    #    Afficher le 3eme onglet
    Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]
    #    Click supprimer pour annuler l'ajout
    ${Str}    Set Variable    ${TC1_POPUP_SANTE_TAB3}[suvi_name_input]
    ${Str}    Get Substring    ${Str}    0    20
    ${locator}    Replace String
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_nouveau]
    ...    999
    ...    ${Str}
    ...    count=1
    Click    ${locator}
    #    Supprimer le suivi
    Click    ${popup_sante}[elements][tab_profil_suivi_med][suivi_supprimer]
    #    Click sur enregistrer et fermer le PopUP
    Click    ${popup_sante}[elements][enregistrer]
    #    Se positionner sur la partie Scolarite
    Click    ${fiche_identite}[elements][scolarite]
    #    Affichage de la PopUp Scolarité
    Popup Scolarite
    ...    AdminManager
    ...    Autres
    ...    CPE
    ...    ${TC1_POPUP_SCOLARITE_TAB1}
    ...    ${TC1_POPUP_SCOLARITE_LIST_TAB1}
    ...    ${TC1_POPUP_SCOLARITE_TAB2}
    ...    ${TC1_POPUP_SCOLARITE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_scolarite}[elements][modifier]
    #    Annuler les modifications
    Click    ${popup_scolarite}[elements][tab_periscolaire][periscolaire]
    Click    ${popup_scolarite}[elements][tab_periscolaire][cantine_lundi]
    Click    ${popup_scolarite}[elements][tab_periscolaire][attendance_vendredi]
    Click    ${popup_scolarite}[elements][tab_membres][membres]
    #    Rechercher le membre scolarie a supprimer
    ${Str}    Set Variable    ${TC1_POPUP_SCOLARITE_TAB3}[membres_name_input]
    ${Str}    Get Substring    ${Str}    0    20
    ${locator}    Replace String
    ...    ${popup_scolarite}[elements][tab_membres][membres_nouveau]
    ...    999
    ...    ${Str}
    ...    count=1
    Click    ${locator}
    #    Click supprimer pour annuler l'ajout
    Click    ${popup_scolarite}[elements][tab_membres][membres_supprimer]
    #    Click sur enregistrer et fermer le PopUP
    Click    ${popup_scolarite}[elements][enregistrer]
    #    Se positionner sur la partie Loisirs
    Click    ${fiche_identite}[elements][loisirs]
    #    Affichage de la PopUp Loisirs
    Popup Loisirs    AdminManager    ${TC1_POPUP_LOISIRS}    ${TC1_POPUP_LIST_LOISIRS}
    #    Afficher \ la PopUp
    Click    ${fiche_identite}[elements][loisirs]
    Click    ${popup_loisirs}[elements][modifier]
    #    Rechercher le loisirs a supprimer
    ${Str}    Set Variable    ${TC1_POPUP_LOISIRS}[loisirs_name_input]
    ${Str}    Get Substring    ${Str}    0    20
    ${locator}    Replace String    ${popup_loisirs}[elements][nouveau]    999    ${Str}    count=1
    Click    ${locator}
    #    Click supprimer pour annuler l'ajout
    Click    ${popup_loisirs}[elements][loisirs_supprimer]
    #    Click sur enregistrer et fermer le PopUP
    Click    ${popup_loisirs}[elements][enregistrer]
    #    Retour haut de page
    Click    ${fiche_identite}[elements][haut_de_page]
    #    Affichage de la page Famille
    Page Famille
    ...    AdminManager
    ...    Famille
    ...    ONCLE
    ...    ${TC1_POPUP_FAMILLE}
    ...    ${TC1_FAMILLE_TEXTES}
    ...    ${TC1_FAMILLE_FRATRIE}
    ...    ${TC1_FAMILLE_MEMBRES}
    #    Ouvrir la PopUp pour supprimer l ajout
    Click    ${popup_famille}[elements][modifier]
    #    Rechercher le memebre a supprimer
    ${str}    Catenate
    ...    SEPARATOR=
    ...    ${TC1_POPUP_FAMILLE}[prenom_input]
    ...    ${SPACE}
    ...    ${TC1_POPUP_FAMILLE}[nom_input]
    ${Str}    Get Substring    ${Str}    0    20
    ${locator}    Replace String    ${popup_famille}[elements][nouveau]    999    ${Str}    count=1
    Click    ${locator}
    #    Click supprimer pour annuler l'ajout
    Click    ${popup_famille}[elements][supprimer]
    Click    ${popup_famille}[elements][enregistrer]
    #    Affichage de la page Peronnalite
    Page Portrait    AdminManager
    #    Affichage de la page Habitudes
    Page Habitudes    AdminManager
    #    Affichage de la page Parcours
    Page Parcours    AdminManager    Recherche Manager
    #    Revenir sur la liste des enfants
    Quitter
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC2-Profil Admin Manager Documents
    [Documentation]    \
    ...    - Profil ADMINISTRATIVE_MANAGER \ : Gest. Admin.
    ...    - (PRO avec profil ID = 5)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_ADMIN_MANAGER_1}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    ${page_accueil}[elements][prev_page]    visible
    Page Accueil
    ...    AdminManager
    ...    ${page_accueil}[elements][lien_enfant_0]
    ...    ${profil_enfant}[elements][espace_enfant_0]
    ...    ${None}
    ...    ${None}
    ...    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Click    ${menu_burger}[elements][open]
    #    Aller sur Documents ajout acte
    Page Documents    AdminManager    Administratif    ${TC2_DOCUMENTS}
    #    Aller sur Documents ajout autres doc
    Page Documents    AdminManager    Autre    ${TC2_DOCUMENTS}
    #    Supprimer les documents ajoutes
    #    Suppression Acte
    Click    ${documents}[elements][cadre_administratif][acte_drop]
    Click    ${documents}[elements][cadre_administratif][acte_supprimer]
    #    Suppression Autres doc
    Click    ${documents}[elements][cadre_administratif][tout]
    Click    ${documents}[elements][cadre_administratif][doc_1_drop]
    Wait For Elements State    ${documents}[elements][cadre_administratif][doc_1_supprimer]    enabled
    Click    ${documents}[elements][cadre_administratif][doc_1_supprimer]
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC3-Profil Referent Documents
    [Documentation]    \
    ...    - Profil REFERENT : Référent ASE
    ...    - (PRO avec profil ID = 1)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_REFERENT_3}
    #    Page Accueil
    Take Screenshot
    &{None}    Create Dictionary
    Take Screenshot
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
    Page Accueil    Referent    ${locator}    ${locator}    7    ${None}    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Click    ${menu_burger}[elements][open]
    #    Aller sur Documents ajout acte
    Page Documents    Referent    Administratif    ${TC3_DOCUMENTS}
    #    Aller sur Documents ajout autres doc
    Page Documents    Referent    Autre    ${TC3_DOCUMENTS}
    #    Supprimer les documents ajoutes
    #    Suppression Acte
    Click    ${documents}[elements][cadre_administratif][acte_drop]
    Click    ${documents}[elements][cadre_administratif][acte_supprimer]
    #    Suppression Autres doc
    Click    ${documents}[elements][cadre_administratif][tout]
    Click    ${documents}[elements][cadre_administratif][doc_1_drop]
    Wait For Elements State    ${documents}[elements][cadre_administratif][doc_1_supprimer]    enabled
    Click    ${documents}[elements][cadre_administratif][doc_1_supprimer]
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC4- Profil Referent Souvenirs
    [Documentation]    \
    ...    - Profil REFERENT : Référent ASE
    ...    - (PRO avec profil ID = 1)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_REFERENT_3}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
    Page Accueil    Referent    ${locator}    ${locator}    7    ${None}    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Click    ${menu_burger}[elements][open]
    #    Aller sur Souvenirs creation 1 album
    Page Souvenirs    Referent    Album    Média1.jpg    Album0    None    ${None}    ${None}
    #    Aller sur Souvenirs creation second album Modif, \ rename ...
    Page Souvenirs
    ...    Referent
    ...    Album
    ...    Média2.jpg
    ...    Album1
    ...    Album2
    ...    ${TC4_PHOTO_INPUT_SOUVENIRS}
    ...    ${TC4_PHOTO_TEXTES}
    #    Supprimer l album 1 ajoute
    Click    ${souvenirs}[elements][album][album_menu]
    Click    ${souvenirs}[elements][album][menu_supprimer]
    Click    ${souvenirs}[elements][album][album_supprimer]
    #    Supprimer l album 2 ajoute
    Click    ${souvenirs}[elements][album][album_menu]
    Click    ${souvenirs}[elements][album][menu_supprimer]
    Click    ${souvenirs}[elements][album][album_supprimer]
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Se deconnecter
    [Teardown]    IHM Test Teardown
