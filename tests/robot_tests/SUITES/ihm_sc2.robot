# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation     Suite de tests relative à la fonctionnalité suivante : Tests de navigation différents profils :
Suite Setup       IHM Suite SetUp    ${a_ENV}    ${HEADLESS}
Resource          ../KEYWORD/ase_pages.robot
Resource          ../DATA/ihm_sc2.robot



*** Variables ***
${a_ENV}          Dev    # Dev / Rcti
${PROXY}          False    # True / False
${BROWSER}        chromium    # chromium / ie

*** Test Cases ***
TC1- Profil Enfant
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil YOUNG (profil ID = 7 ) : Enfant / Jeune
    ...    - Profil YOUNG_ADULT (profil ID = 8 ) → Jeune Majeur
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Enfant
    KC Login    ${KC_PROFIL_ENFANT_1}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    ${profil_enfant}[elements][espace_enfant_0]    Enabled
    ${locator}    ReturnID    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
    Page Accueil    Enfant    None    ${locator}    ${None}    ${None}    ${TC1_PROFIL_ENFANT_TEXTES}
    #    Page Fiche Identite SANS passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    Enfant    None    None    None    ${TC1_FICHE_IDENTITE_TEXTES}
    #    Affichage de la page Famille
    Page Famille    Enfant    None    None    ${None}    ${TC1_FAMILLE_TEXTES}    ${TC1_FAMILLE_FRATRIE}    ${TC1_FAMILLE_MEMBRES}
    #    Affichage de la page Peronnalite
    Page Portrait    Enfant
    #    Affichage de la page Habitudes
    Page Habitudes    Enfant
    #    Affichage de la page Parcours
    Page Parcours    Enfant    Recherche Enfant
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC2-Profil Referent
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil REFERENT : Référent ASE
    ...    - (PRO avec profil ID = 1)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Manager
    KC Login    ${KC_PROFIL_REFERENT_2}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
    # Click Create Account By Child Name    Louis    ${KC_profil_enfant_1}[login]
    Page Accueil    Referent    ${locator}    ${locator}    7    None    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Page Fiche Identite AVEC passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    Referent    Sante    Scolarite    Loisirs    ${TC2_FICHE_IDENTITE_TEXTES}
    #    Se positionner sur la partie Sante
    Click    ${fiche_identite}[elements][sante]
    #    Affichage de la PopUp Sante
    Popup Sante    Referent    Dermatologie    ${TC2_POPUP_SANTE_TAB1}    ${TC2_POPUP_SANTE_LIST_TAB1}    ${TC2_POPUP_SANTE_TAB2}    ${TC2_POPUP_SANTE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_sante}[elements][modifier]
    #    Afficher le 3eme onglet
    Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]
    #    Afficher le 3eme onglet
    Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]

    Recherche Et Suppression D'un Elément
    ...    ${TC2_POPUP_SANTE_TAB3}[suvi_name_input]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_nouveau]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_supprimer]
    ...    ${popup_sante}[elements][enregistrer]
    #    Click sur enregistrer et fermer le PopUP

    #    Se positionner sur la partie Scolarite
    Click    ${fiche_identite}[elements][scolarite]
    #    Affichage de la PopUp Scolarité
    Popup Scolarite    Referent    Autres    CPE    ${TC2_POPUP_SCOLARITE_TAB1}    ${TC2_POPUP_SCOLARITE_LIST_TAB1}    ${TC2_POPUP_SCOLARITE_TAB2}    ${TC2_POPUP_SCOLARITE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_scolarite}[elements][modifier]
    #    Annuler les modifications
    Click    ${popup_scolarite}[elements][tab_periscolaire][periscolaire]
    Click    ${popup_scolarite}[elements][tab_periscolaire][cantine_lundi]
    Click    ${popup_scolarite}[elements][tab_periscolaire][attendance_vendredi]
    Click    ${popup_scolarite}[elements][tab_membres][membres]
    #    Rechercher le membre scolarie a supprimer

    Recherche Et Suppression D'un Elément
    ...    ${TC2_POPUP_SCOLARITE_TAB3}[membres_name_input]
    ...    ${popup_scolarite}[elements][tab_membres][membres_nouveau]
    ...    ${popup_scolarite}[elements][tab_membres][membres_supprimer]
    ...    ${popup_scolarite}[elements][enregistrer]

    #    Se positionner sur la partie Loisirs
    Click    ${fiche_identite}[elements][loisirs]
    #    Affichage de la PopUp Loisirs
    Popup Loisirs    Referent    ${TC2_POPUP_LOISIRS}    ${TC2_POPUP_LIST_LOISIRS}
    #    Afficher \ la PopUp
    Click    ${fiche_identite}[elements][loisirs]
    Click    ${popup_loisirs}[elements][modifier]

    Recherche Et Suppression D'un Elément
    ...    ${TC2_POPUP_LOISIRS}[loisirs_name_input]
    ...    ${popup_loisirs}[elements][nouveau]
    ...    ${popup_loisirs}[elements][loisirs_supprimer]
    ...    ${popup_loisirs}[elements][enregistrer]

    #    Retour haut de page
    Click    ${fiche_identite}[elements][haut_de_page]
    #    Affichage de la page Famille
    Page Famille    Referent    Famille    ONCLE    ${TC2_POPUP_FAMILLE}    ${TC2_FAMILLE_TEXTES}    ${TC2_FAMILLE_FRATRIE}    ${TC2_FAMILLE_MEMBRES}
    #    Ouvrir la PopUp pour supprimer l ajout
    Click    ${popup_famille}[elements][modifier]

    Recherche Et Suppression D'un Membre De Famille
    ...    ${TC2_POPUP_FAMILLE}[prenom_input]
    ...    ${TC2_POPUP_FAMILLE}[nom_input]
    ...    ${popup_famille}[elements][nouveau]
    ...    ${popup_famille}[elements][supprimer]
    ...    ${popup_famille}[elements][enregistrer]

    #    Affichage de la page Peronnalite
    Page Portrait    Referent
    #    Affichage de la page Habitudes
    Page Habitudes    Referent
    #    Affichage de la page Parcours
    Page Parcours    Referent    Recherche Referent
    #    Revenir sur la liste des enfants
    Quitter
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC3-Profil Family
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil FAMILY : (profil ID = 10 )
    ...    - Père (profil ID = 10 ) et (FAMILLE avec Lien ID = 1)
    ...
    ...    Lien ID : Si \ (profil ID = 10 )
    ...    - 1 :PARENT (Père, Mère)
    ...    - 2 :FRERE
    ...    - 3 :SOEUR
    ...    - 4 :GRAND-PARENT
    ...    - 5 :TUTEUR
    ...    - 6 :TANTE
    ...    - 7 :ONCLE
    ...    - 8 :TDC (Tier de confiance)
    ...    - 9 :AUTRES
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Family
    KC Login    ${KC_PROFIL_FAMILY_3}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
    Page Accueil    Family    ${locator}    ${locator}    4    None    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Page Fiche Identite AVEC passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    Family    None    None    None    ${TC3_FICHE_IDENTITE_TEXTES}
    #    Se positionner sur la partie Sante
    Click    ${fiche_identite}[elements][sante]
    #    Affichage de la PopUp Sante
    Popup Sante    Family    None    ${None}    ${None}    ${None}    ${None}
    #    Se positionner sur la partie Scolarite
    Click    ${fiche_identite}[elements][scolarite]
    #    Affichage de la PopUp Scolarité
    Popup Scolarite    Family    None    None    ${None}    ${None}    ${None}    ${None}
    #    Afficher \ la PopUp
    #    Se positionner sur la partie Loisirs
    Click    ${fiche_identite}[elements][loisirs]
    #    Affichage de la PopUp Loisirs
    Popup Loisirs    Family    ${None}    ${None}
    #    Retour haut de page
    Click    ${fiche_identite}[elements][information_identite]
    #    Affichage de la page Famille
    Page Famille    Family    None    None    ${None}    ${TC3_FAMILLE_TEXTES}    ${TC3_FAMILLE_FRATRIE}    ${TC3_FAMILLE_MEMBRES}
    #    Affichage de la page Peronnalite
    Page Portrait    Family
    #    Affichage de la page Habitudes
    Page Habitudes    Family
    #    Affichage de la page Parcours
    Page Parcours    Family    Recherche Family
    #    Revenir sur la liste des enfants
    #    Click    ${menu_burger}[elements][open]
    Quitter
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC4-Profil Educator
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil EDUCATOR : Educateurs
    ...    - (PRO avec profil ID = 6)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Educator
    KC Login    ${KC_PROFIL_EDUCATOR_4}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Leo
    Page Accueil    Educator    ${locator}    ${locator}    2    None    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Page Fiche Identite AVEC passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    Educator    Sante    Scolarite    Loisirs    ${TC4_FICHE_IDENTITE_TEXTES}
    #    Se positionner sur la partie Sante
    Click    ${fiche_identite}[elements][sante]
    #    Affichage de la PopUp Sante
    Popup Sante    Educator    Dermatologie    ${TC4_POPUP_SANTE_TAB1}    ${TC4_POPUP_SANTE_LIST_TAB1}    ${TC4_POPUP_SANTE_TAB2}    ${TC4_POPUP_SANTE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_sante}[elements][modifier]
    #    Afficher le 3eme onglet
    Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]
    Recherche Et Suppression D'un Elément
    ...    ${TC4_POPUP_SANTE_TAB3}[suvi_name_input]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_nouveau]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_supprimer]
    ...    ${popup_sante}[elements][enregistrer]
    
    #    Se positionner sur la partie Scolarite
    Click    ${fiche_identite}[elements][scolarite]
    #    Affichage de la PopUp Scolarité
    Popup Scolarite    Educator    Autres    CPE    ${TC4_POPUP_SCOLARITE_TAB1}    ${TC4_POPUP_SCOLARITE_LIST_TAB1}    ${TC4_POPUP_SCOLARITE_TAB2}    ${TC4_POPUP_SCOLARITE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_scolarite}[elements][modifier]
    #    Annuler les modifications
    Click    ${popup_scolarite}[elements][tab_periscolaire][periscolaire]
    Click    ${popup_scolarite}[elements][tab_periscolaire][cantine_lundi]
    Click    ${popup_scolarite}[elements][tab_periscolaire][attendance_vendredi]
    Click    ${popup_scolarite}[elements][tab_membres][membres]

    Recherche Et Suppression D'un Elément
    ...    ${TC4_POPUP_SCOLARITE_TAB3}[membres_name_input]
    ...    ${popup_scolarite}[elements][tab_membres][membres_nouveau]
    ...    ${popup_scolarite}[elements][tab_membres][membres_supprimer]
    ...    ${popup_scolarite}[elements][enregistrer]

    #    Se positionner sur la partie Loisirs
    Click    ${fiche_identite}[elements][loisirs]
    #    Affichage de la PopUp Loisirs
    Popup Loisirs    Educator    ${TC4_POPUP_LOISIRS}    ${TC4_POPUP_LIST_LOISIRS}
    #    Afficher \ la PopUp
    Click    ${fiche_identite}[elements][loisirs]
    Click    ${popup_loisirs}[elements][modifier]

    Recherche Et Suppression D'un Elément
    ...    ${TC4_POPUP_LOISIRS}[loisirs_name_input]
    ...    ${popup_loisirs}[elements][nouveau]
    ...    ${popup_loisirs}[elements][loisirs_supprimer]
    ...    ${popup_loisirs}[elements][enregistrer]

    #    Retour haut de page
    Click    ${fiche_identite}[elements][haut_de_page]
    #    Affichage de la page Famille
    Page Famille    Educator    Famille    TUTEUR    ${TC4_POPUP_FAMILLE}    ${TC4_FAMILLE_TEXTES}    ${None}    ${None}
    #    Ouvrir la PopUp pour supprimer l ajout
    Click    ${popup_famille}[elements][modifier]

    Recherche Et Suppression D'un Membre De Famille
    ...    ${TC4_POPUP_FAMILLE}[prenom_input]
    ...    ${TC4_POPUP_FAMILLE}[nom_input]
    ...    ${popup_famille}[elements][nouveau]
    ...    ${popup_famille}[elements][supprimer]
    ...    ${popup_famille}[elements][enregistrer]

    #    Affichage de la page Peronnalite
    Page Portrait    Educator
    #    Affichage de la page Habitudes
    Page Habitudes    Educator
    #    Affichage de la page Parcours
    Page Parcours    Educator    Recherche Educator
    #    Revenir sur la liste des enfants
    Quitter
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC5-Profil Supervisor
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil SUPERVISOR (profil ID = 9 ) : Tuteur
    ...    - Avec (FAMILLE Lien ID = 5)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Supervisor
    KC Login    ${KC_PROFIL_SUPERVISOR_5}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
    Page Accueil    Supervisor    ${locator}    ${locator}    3    None    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]
    #    Page Fiche Identite AVEC passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    Supervisor    Sante    Scolarite    Loisirs    ${TC5_FICHE_IDENTITE_TEXTES}
    #    Se positionner sur la partie Sante
    Click    ${fiche_identite}[elements][sante]
    #    Affichage de la PopUp Sante
    Popup Sante    Supervisor    Dermatologie    ${TC5_POPUP_SANTE_TAB1}    ${TC5_POPUP_SANTE_LIST_TAB1}    ${TC5_POPUP_SANTE_TAB2}    ${TC5_POPUP_SANTE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_sante}[elements][modifier]
    #    Afficher le 3eme onglet
    Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]

    Recherche Et Suppression D'un Elément
    ...    ${TC5_POPUP_SANTE_TAB3}[suvi_name_input]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_nouveau]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_supprimer]
    ...    ${popup_sante}[elements][enregistrer]

    #    Se positionner sur la partie Scolarite
    Click    ${fiche_identite}[elements][scolarite]
    #    Affichage de la PopUp Scolarité
    Popup Scolarite    Supervisor    Autres    CPE    ${TC5_POPUP_SCOLARITE_TAB1}    ${TC5_POPUP_SCOLARITE_LIST_TAB1}    ${TC5_POPUP_SCOLARITE_TAB2}    ${TC5_POPUP_SCOLARITE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_scolarite}[elements][modifier]
    #    Annuler les modifications
    Click    ${popup_scolarite}[elements][tab_periscolaire][periscolaire]
    Click    ${popup_scolarite}[elements][tab_periscolaire][cantine_lundi]
    Click    ${popup_scolarite}[elements][tab_periscolaire][attendance_vendredi]
    Click    ${popup_scolarite}[elements][tab_membres][membres]
    #    Rechercher le membre scolarie a supprimer

    Recherche Et Suppression D'un Elément
    ...    ${TC5_POPUP_SCOLARITE_TAB3}[membres_name_input]
    ...    ${popup_scolarite}[elements][tab_membres][membres_nouveau]
    ...    ${popup_scolarite}[elements][tab_membres][membres_supprimer]
    ...    ${popup_scolarite}[elements][enregistrer]

    #    Se positionner sur la partie Loisirs
    Click    ${fiche_identite}[elements][loisirs]
    #    Affichage de la PopUp Loisirs
    Popup Loisirs    Supervisor    ${TC5_POPUP_LOISIRS}    ${TC5_POPUP_LIST_LOISIRS}
    #    Afficher \ la PopUp
    Click    ${fiche_identite}[elements][loisirs]
    Click    ${popup_loisirs}[elements][modifier]

    Recherche Et Suppression D'un Elément
    ...    ${TC5_POPUP_LOISIRS}[loisirs_name_input]
    ...    ${popup_loisirs}[elements][nouveau]
    ...    ${popup_loisirs}[elements][loisirs_supprimer]
    ...    ${popup_loisirs}[elements][enregistrer]
    #    Retour haut de page
    Click    ${fiche_identite}[elements][haut_de_page]
    #    Affichage de la page Famille
    Page Famille    Supervisor    Famille    TUTEUR    ${TC5_POPUP_FAMILLE}    ${TC5_FAMILLE_TEXTES}    ${None}    ${TC5_FAMILLE_MEMBRES}
    #    Ouvrir la PopUp pour supprimer l ajout
    Click    ${popup_famille}[elements][modifier]
    Recherche Et Suppression D'un Membre De Famille
    ...    ${TC5_POPUP_FAMILLE}[prenom_input]
    ...    ${TC5_POPUP_FAMILLE}[nom_input]
    ...    ${popup_famille}[elements][nouveau]
    ...    ${popup_famille}[elements][supprimer]
    ...    ${popup_famille}[elements][enregistrer]

    #    Affichage de la page Peronnalite
    Page Portrait    Supervisor
    #    Affichage de la page Habitudes
    Page Habitudes    Supervisor
    #    Affichage de la page Parcours
    Page Parcours    Supervisor    Recherche Supervisor
    #    Revenir sur la liste des enfants
    Quitter
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC6- Profil Dept Manager
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil DEPARTMENT_MANAGER : Direction Dpt.
    ...    - (PRO avec profil ID = 4)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Department Manager
    KC Login    ${KC_PROFIL_DEPT_MANAGER_6}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    ${page_accueil}[elements][prev_page]    visible
    Page Accueil    DeptManager    ${page_accueil}[elements][lien_enfant_0]    ${profil_enfant}[elements][espace_enfant_0]    ${None}    ${None}    ${None}
    #    Page Fiche Identite AVEC passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    DeptManager    None    None    None    ${TC6_FICHE_IDENTITE_TEXTES}
    #    Affichage de la page Famille
    Page Famille    DeptManager    None    None    ${None}    ${TC6_FAMILLE_TEXTES}    ${TC6_FAMILLE_FRATRIE}    ${TC6_FAMILLE_MEMBRES}
    #    Affichage de la page Parcours
    Page Parcours    DeptManager    Recherche DeptManager
    #    Revenir sur la liste des enfants
    Quitter
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC7- Profil Officer
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil OFFICER : Délégué / Resp. ASE
    ...    - (PRO avec profil ID = 3)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Officer
    KC Login    ${KC_PROFIL_OFFICER_7}
    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    ${page_accueil}[elements][prev_page]    visible
    Page Accueil    Officer    ${page_accueil}[elements][lien_enfant_0]    ${profil_enfant}[elements][espace_enfant_0]    ${None}   ${None}    ${None}
    #    Page Fiche Identite AVEC passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    Officer    Sante    Scolarite    Loisirs    ${TC7_FICHE_IDENTITE_TEXTES}
    #    Se positionner sur la partie Sante
    Click    ${fiche_identite}[elements][sante]
    #    Affichage de la PopUp Sante
    Popup Sante    Officer    Dermatologie    ${TC7_POPUP_SANTE_TAB1}    ${TC7_POPUP_SANTE_LIST_TAB1}    ${TC7_POPUP_SANTE_TAB2}    ${TC7_POPUP_SANTE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_sante}[elements][modifier]
    #    Afficher le 3eme onglet
    Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]

    Recherche Et Suppression D'un Elément
    ...    ${TC7_POPUP_SANTE_TAB3}[suvi_name_input]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_nouveau]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_supprimer]
    ...    ${popup_sante}[elements][enregistrer]

    #    Se positionner sur la partie Scolarite
    Click    ${fiche_identite}[elements][scolarite]
    #    Affichage de la PopUp Scolarité
    Popup Scolarite    Officer    Autres    CPE    ${TC7_POPUP_SCOLARITE_TAB1}    ${TC7_POPUP_SCOLARITE_LIST_TAB1}    ${TC7_POPUP_SCOLARITE_TAB2}    ${TC7_POPUP_SCOLARITE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_scolarite}[elements][modifier]
    #    Annuler les modifications
    Click    ${popup_scolarite}[elements][tab_periscolaire][periscolaire]
    Click    ${popup_scolarite}[elements][tab_periscolaire][cantine_lundi]
    Click    ${popup_scolarite}[elements][tab_periscolaire][attendance_vendredi]
    Click    ${popup_scolarite}[elements][tab_membres][membres]
    #    Rechercher le membre scolarie a supprimer

    Recherche Et Suppression D'un Elément
    ...    ${TC7_POPUP_SCOLARITE_TAB3}[membres_name_input]
    ...    ${popup_scolarite}[elements][tab_membres][membres_nouveau]
    ...    ${popup_scolarite}[elements][tab_membres][membres_supprimer]
    ...    ${popup_scolarite}[elements][enregistrer]

    #    Se positionner sur la partie Loisirs
    Click    ${fiche_identite}[elements][loisirs]
    #    Affichage de la PopUp Loisirs
    Popup Loisirs    Officer    ${TC7_POPUP_LOISIRS}    ${TC7_POPUP_LIST_LOISIRS}
    #    Afficher \ la PopUp
    Click    ${fiche_identite}[elements][loisirs]
    Click    ${popup_loisirs}[elements][modifier]

    Recherche Et Suppression D'un Elément
    ...    ${TC7_POPUP_LOISIRS}[loisirs_name_input]
    ...    ${popup_loisirs}[elements][nouveau]
    ...    ${popup_loisirs}[elements][loisirs_supprimer]
    ...    ${popup_loisirs}[elements][enregistrer]

    #    Retour haut de page
    Click    ${fiche_identite}[elements][haut_de_page]
    #    Affichage de la page Famille
    Page Famille    Officer    Famille    ONCLE    ${TC7_POPUP_FAMILLE}    ${TC7_FAMILLE_TEXTES}    ${TC7_FAMILLE_FRATRIE}    ${TC7_FAMILLE_MEMBRES}
    #    Ouvrir la PopUp pour supprimer l ajout
    Click    ${popup_famille}[elements][modifier]

    Recherche Et Suppression D'un Membre De Famille
    ...    ${TC7_POPUP_FAMILLE}[prenom_input]
    ...    ${TC7_POPUP_FAMILLE}[nom_input]
    ...    ${popup_famille}[elements][nouveau]
    ...    ${popup_famille}[elements][supprimer]
    ...    ${popup_famille}[elements][enregistrer]

    #    Affichage de la page Peronnalite
    Page Portrait    Officer
    #    Affichage de la page Habitudes
    Page Habitudes    Officer
    #    Affichage de la page Parcours
    Page Parcours    Officer    Recherche Officer
    #    Revenir sur la liste des enfants
    Quitter
    #    Se deconnecter
    [Teardown]    IHM Test Teardown

TC8-Profil Assistant Family
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil FAMILY_ASSISTANT : Assistant Familial
    ...    - (PRO avec profil ID = 2)
    [Setup]    IHM Test SetUp    ${a_ENV}
    #    Page de connexion / profil Family_Assistant
    KC Login    ${KC_PROFIL_ASSISTANT_8}

    #    Page Accueil
    &{None}    Create Dictionary
    Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Anaïs
    Page Accueil    Family_Assistant    ${locator}    ${locator}    1    None    ${None}
    #    Click    ${menu_burger}[elements][croix_icon]

    #    Page Fiche Identite AVEC passage dans les 3 parties : Sante, Scolarite et Loisirs
    Page Fiche Identite    Family_Assistant    Sante    Scolarite    Loisirs    ${TC8_FICHE_IDENTITE_TEXTES}

    #    Se positionner sur la partie Sante
    Click    ${fiche_identite}[elements][sante]
    #    Affichage de la PopUp Sante
    Popup Sante    Family_Assistant    Dermatologie    ${TC8_POPUP_SANTE_TAB1}    ${TC8_POPUP_SANTE_LIST_TAB1}    ${TC8_POPUP_SANTE_TAB2}    ${TC8_POPUP_SANTE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_sante}[elements][modifier]
    #    Afficher le 3eme onglet
    Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]
    #    Afficher le 3eme onglet
    Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]
    Recherche Et Suppression D'un Elément
    ...    ${TC8_POPUP_SANTE_TAB3}[suvi_name_input]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_nouveau]
    ...    ${popup_sante}[elements][tab_profil_suivi_med][suivi_supprimer]
    #    Click sur enregistrer et fermer le PopUP
    Click    ${popup_sante}[elements][enregistrer]

    #    Se positionner sur la partie Scolarite
    Click    ${fiche_identite}[elements][scolarite]
    #    Affichage de la PopUp Scolarité
    Popup Scolarite    Family_Assistant    Autres    CPE    ${TC8_POPUP_SCOLARITE_TAB1}    ${TC8_POPUP_SCOLARITE_LIST_TAB1}    ${TC8_POPUP_SCOLARITE_TAB2}    ${TC8_POPUP_SCOLARITE_TAB3}
    #    Afficher \ la PopUp
    Click    ${popup_scolarite}[elements][modifier]
    #    Annuler les modifications
    Click    ${popup_scolarite}[elements][tab_periscolaire][periscolaire]
    Click    ${popup_scolarite}[elements][tab_periscolaire][cantine_lundi]
    Click    ${popup_scolarite}[elements][tab_periscolaire][attendance_vendredi]
    Click    ${popup_scolarite}[elements][tab_membres][membres]

    Recherche Et Suppression D'un Elément
    ...    ${TC8_POPUP_SCOLARITE_TAB3}[membres_name_input]
    ...    ${popup_scolarite}[elements][tab_membres][membres_nouveau]
    ...    ${popup_scolarite}[elements][tab_membres][membres_supprimer]
    #    Click sur enregistrer et fermer le PopUP
    Click    ${popup_scolarite}[elements][enregistrer]

    #    Se positionner sur la partie Loisirs
    Click    ${fiche_identite}[elements][loisirs]
    #    Affichage de la PopUp Loisirs
    Popup Loisirs    Family_Assistant    ${TC8_POPUP_LOISIRS}    ${TC8_POPUP_LIST_LOISIRS}
    #    Afficher \ la PopUp
    Click    ${fiche_identite}[elements][loisirs]
    Click    ${popup_loisirs}[elements][modifier]
    Recherche Et Suppression D'un Elément
    ...    ${TC8_POPUP_LOISIRS}[loisirs_name_input]
    ...    ${popup_loisirs}[elements][nouveau]
    ...    ${popup_loisirs}[elements][loisirs_supprimer]
    #    Click sur enregistrer et fermer le PopUP
    Click    ${popup_loisirs}[elements][enregistrer]

    #    Retour haut de page
    Click    ${fiche_identite}[elements][haut_de_page]
    #    Affichage de la page Famille
    Page Famille    Family_Assistant    Famille    ONCLE    ${TC8_POPUP_FAMILLE}    ${None}    ${None}    ${None}
    #    Ouvrir la PopUp pour supprimer l ajout
    Click    ${popup_famille}[elements][modifier]
    #    Rechercher le memebre a supprimer
    Recherche Et Suppression D'un Membre De Famille
    ...    ${TC8_POPUP_FAMILLE}[prenom_input]
    ...    ${TC8_POPUP_FAMILLE}[nom_input]
    ...    ${popup_famille}[elements][nouveau]
    ...    ${popup_famille}[elements][supprimer]
    Click    ${popup_famille}[elements][enregistrer]

    #    Affichage de la page Peronnalite
    Page Portrait    Family_Assistant
    #    Affichage de la page Habitudes
    Page Habitudes    Family_Assistant
    #    Affichage de la page Parcours
    Page Parcours    Family_Assistant    Recherche Referent

    #    Revenir sur la liste des enfants
    Quitter
    #    Se deconnecter
    [Teardown]    IHM Test Teardown


TC1- Profil Enfant 2
    [Documentation]    Connexion par profil :
    ...
    ...    - Profil YOUNG (profil ID = 7 ) : Enfant / Jeune
    ...    - Profil YOUNG_ADULT (profil ID = 8 ) → Jeune Majeur
    [Setup]    IHM Test SetUp    ${a_ENV}
    # Test avec profil enfant
    Tester Profil    Enfant    ${KC_PROFIL_ENFANT_1}    ${TC1_PROFIL_ENFANT_TEXTES}    Portrait
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB1_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB1}
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB2_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB2}
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB3_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB3}   ${a_ENV}
    # Test avec profil référent
    Tester Profil    Referent    ${KC_PROFIL_REFERENT_2}    ${None}    Portrait
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB1_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB1}
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB2_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB2} 
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB3_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB3}    ${a_ENV}
    Tester Profil    Family    ${KC_PROFIL_FAMILY_3}    ${None}    Portrait
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB1_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB1}
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB2_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB2} 
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB3_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB3}    ${a_ENV}
    # Tester Profil    Educator    ${KC_profil_educator_4}    ${None}    Portrait
    # ...    ${TC9_popup_centre_interets_tab1_textes}    ${TC9_popup_centre_interets_tab1}
    # ...    ${TC9_popup_centre_interets_tab2_textes}    ${TC9_popup_centre_interets_tab2}
    # ...    ${TC9_popup_centre_interets_tab3_textes}    ${TC9_popup_centre_interets_tab3}  ${a_ENV}
    Tester Profil    Supervisor    ${KC_PROFIL_SUPERVISOR_5}    ${None}    Portrait
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB1_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB1}
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB2_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB2}
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB3_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB3}    ${a_ENV}
    # Tester Profil    DeptManager    ${KC_profil_dept_manager_6}    ${None}    Portrait
    # ...    ${TC9_popup_centre_interets_tab1_textes}    ${TC9_popup_centre_interets_tab1}
    # ...    ${TC9_popup_centre_interets_tab2_textes}    ${TC9_popup_centre_interets_tab2}
    # ...    ${TC9_popup_centre_interets_tab3_textes}    ${TC9_popup_centre_interets_tab3}    ${a_ENV}
    Tester Profil    Officer    ${KC_PROFIL_OFFICER_7}    ${None}    Portrait
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB1_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB1}
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB2_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB2}
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB3_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB3}    ${a_ENV}
    # Tester Profil    Family_Assistant    ${KC_profil_assistant_8}    ${None}    Portrait
    # ...    ${TC9_popup_centre_interets_tab1_textes}    ${TC9_popup_centre_interets_tab1}
    # ...    ${TC9_popup_centre_interets_tab2_textes}    ${TC9_popup_centre_interets_tab2}
    # ...    ${TC9_popup_centre_interets_tab3_textes}    ${TC9_popup_centre_interets_tab3}  ${a_ENV}
    # Test final avec profil enfant et clear
    Tester Profil    clear    ${KC_PROFIL_ENFANT_1}    ${TC1_PROFIL_ENFANT_TEXTES}   Portrait
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB1_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB1} 
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB2_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB2} 
    ...    ${TC9_POPUP_CENTRE_INTERETS_TAB3_TEXTES}    ${TC9_POPUP_CENTRE_INTERETS_TAB3}    ${a_ENV}

