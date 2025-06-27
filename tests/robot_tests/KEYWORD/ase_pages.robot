# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation     Keywords transverses :
...               - Gestion des écrans IHM
Library           Collections
Library           OperatingSystem
Resource          ../resources/web/ihm_technical.resource
Resource          ../resources/common/Keywords.resource


*** Variables ***
${SEARCH_INPUT}    id=searchEvent
${TABLE_ROWS}    xpath=//tbody/tr
${CHILD_NAME_CELL}    xpath=.//td[1]

*** Keywords ***
Rechercher Un Enfant
    [Documentation]    Recherche un enfant dans la liste et vérifie que les résultats correspondent
    [Arguments]    ${search_term}

    # Attendre que la barre de recherche soit visible
    Wait For Elements State    ${SEARCH_INPUT}    visible

    # Effacer le champ de recherche et saisir le terme de recherche
    Fill Text    ${SEARCH_INPUT}    ${search_term}

    # Attendre que les résultats soient filtrés (petit délai)
    Sleep    0.5s

    # Récupérer tous les enfants visibles après la recherche
    ${visible_children}    Browser.Get Elements    ${TABLE_ROWS}

    # Vérifier que chaque enfant visible contient le terme recherché
    FOR    ${child_row}    IN    @{visible_children}
        ${name_text}    Get Text    ${child_row} >> ${CHILD_NAME_CELL}
        Should Contain    ${name_text}    ${search_term}    Le nom de l'enfant ne contient pas le terme recherché
    END

    # Retourner le nombre d'enfants trouvés
    ${count}    Get Length    ${visible_children}
    RETURN    ${count}

Vérifier Données Après Recherche
    [Documentation]    Vérifie les données d'un enfant spécifique après recherche
    [Arguments]    ${nom_enfant}    ${ville_attendue}=${EMPTY}    ${referent_attendu}=${EMPTY}

    # Rechercher l'enfant
    ${count}    Rechercher Un Enfant    ${nom_enfant}

    # Vérifier qu'un seul enfant a été trouvé
    Should Be Equal As Integers    ${count}    1    Nombre incorrect d'enfants trouvés

    # Si une ville est spécifiée, vérifier qu'elle correspond
    IF    "${ville_attendue}" != "${EMPTY}"
        ${ville_text}    Get Text    xpath=//tbody/tr[1]/td[5]
        Should Be Equal    ${ville_text}    ${ville_attendue}    La ville ne correspond pas
    END

    # Si un référent est spécifié, vérifier qu'il correspond
    IF    "${referent_attendu}" != "${EMPTY}"
        ${referent_text}    Get Text    xpath=//tbody/tr[1]/td[4]
        Should Contain    ${referent_text}    ${referent_attendu}    Le référent ne correspond pas
    END

Vérifier Profil Enfant
    [Documentation]    Vérifie le profil d'un enfant en cliquant sur l'icône de profil
    [Arguments]    ${nom_enfant}

    # Rechercher l'enfant
    Rechercher Un Enfant    ${nom_enfant}

    # Trouver l'index de la ligne (commence à 0)
    ${rows}    Browser.Get Elements    ${TABLE_ROWS}
    ${index}    Set Variable    0

    FOR    ${row}    IN    @{rows}
        ${name_text}    Get Text    ${row} >> ${CHILD_NAME_CELL}
        IF    "${nom_enfant}" in "${name_text}"
            # Cliquer sur l'icône de profil en utilisant l'ID
            Click    id=profile_${index}
            BREAK
        END
        ${index}    Evaluate    ${index} + 1
    END

    # Attendre que la page de profil se charge
    Sleep    1s

Effacer Recherche
    [Documentation]    Efface la barre de recherche pour afficher tous les enfants
    Fill Text    ${SEARCH_INPUT}    ${EMPTY}
    Sleep    0.5s

Naviguer Vers Page Suivante
    [Documentation]    Navigue vers la page suivante de la liste des enfants
    Click    id=nextPage
    Sleep    0.5s

Naviguer Vers Page Précédente
    [Documentation]    Navigue vers la page précédente de la liste des enfants
    Click    id=previousPage
    Sleep    0.5s

Aller À La Page
    [Documentation]    Va directement à une page spécifique
    [Arguments]    ${numero_page}
    Click    id=page_${numero_page}
    Sleep    0.5s

Créer Compte Enfant
    [Documentation]    Clique sur le bouton pour créer un compte pour un enfant spécifique
    [Arguments]    ${nom_enfant}

    # Rechercher l'enfant
    Rechercher Un Enfant    ${nom_enfant}

    # Trouver la ligne contenant l'enfant
    ${rows}=    Browser.Get Elements    ${TABLE_ROWS}

    FOR    ${row}    IN    @{rows}
        ${name_text}=    Get Text    ${row} >> ${CHILD_NAME_CELL}
        IF    "${nom_enfant}" in "${name_text}"
            # Extraire l'ID du bouton à partir du texte (format: nom_prenom_ID)
            ${full_name}=    Get Regexp Matches    ${name_text}    (.+?)(?=<br|$)    1
            ${id_match}=    Get Regexp Matches    ${full_name[0]}    .*?_(\\d+)    1

            IF    ${id_match}
                ${id}=    Set Variable    ${id_match[0]}
                # Cliquer sur le bouton de création de compte
                Click    id=createUserModal-${id}
                BREAK
            END
        END
    END

    # Attendre que le modal de création de compte s'affiche
    Sleep    1s

Page Accueil
    [Arguments]    ${profil}    ${page}    ${page_enfant}    ${Check_Accueil}    ${Libelles_Accueil}    ${Libelles_Enfant}    ${nom_enfant}=${EMPTY}
    [Documentation]    Affichage Page Accueil :
    ...    - {profil} : Profil
    ...    - {page} : Page à affciher ensuite si profil = Manager , Family, Educator
    ...    - {page_enfant} : Selection de l'espace enfant
    ...    - Affcihage spécifique pour : Officer, Dept Manager
    ...    - {Check_Accueil}, {Libelles_Accueil} : Valeur à vérifier ou liste des champs à vérifier page Accueil
    ...    - {Libelles_Enfant} : Valeur à vérifier ou liste des champs à vérifier page enfant
    Comment    Affichage selon profil
    IF    '${profil}' == 'Referent' or '${profil}' == 'Family' or '${profil}' == 'Family_Assistant' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor'
        Wait For Elements State    ${page}    Enabled
        Comment    Vérifier le nombre de boutons sur la page
        Browser.Get Element Count    ${page_accueil}[elements][button_espace]    ==    ${Check_Accueil}
        Click    ${page}
        Click    ${profil_enfant}[elements][acceuil_icon]
        Wait For Elements State    ${page_enfant}    Enabled
        ${locator}    ReturnID    ${page_enfant}    nom_enfant=${nom_enfant}
        Click    ${locator}
    END
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Officer' or '${profil}' == 'DeptManager'
        Vérifier Données Après Recherche    Louis    Nice    Alice Lemoine
        Verification Text By TextValue    ${Check_Accueil}    ${page_accueil}[elements]
        Verification Libelles    ${Libelles_Accueil}    ${page_accueil}[elements]
        Comment    Si plusieurs pages alors on essaye une navigation puis verification page 1
        ${class}    Browser.Get Attribute    ${page_accueil}[elements][pages]    class
        IF    '${class}' == 'page-item'
            Click    ${page_accueil}[elements][next_page]
            Click    ${page_accueil}[elements][page_2]
            Click    ${page_accueil}[elements][prev_page]
            Click    ${page_accueil}[elements][page_1]
            Verification Text By TextValue    ${Check_Accueil}    ${page_accueil}[elements]
            Verification Libelles    ${Libelles_Accueil}    ${page_accueil}[elements]
        END
        Click    ${page}
        Click    ${page_enfant}
    END
    IF    '${profil}' == 'Enfant'
        Click    ${profil_enfant}[elements][accueil]
        Verification Libelles    ${Libelles_Enfant}    ${profil_enfant}[elements]
        Click    ${page_enfant}
    END

Page Fiche Identite
    [Arguments]    ${profil}    ${sante}    ${scolarite}    ${loisirs}    ${List_Textes}
    [Documentation]    Affichage : Page Fiche Identite par profil :
    ...    - {profil} : Profil
    ...    - {sante} : Pour afficher la PopUP santé
    ...    - {scolarite} : Pour afficher la PopUP scolarité
    ...    - {loisirs} : Pour afficher la PopUP loisirs
    ...    - {List_Textes} : liste des textes à vérifier sur la page
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Family' or '${profil}' == 'Family_Assistant' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'Enfant'
        Wait For Elements State    ${profil_enfant}[elements][fiche_identite]    Enabled
        Click    ${profil_enfant}[elements][fiche_identite]
        Click    ${fiche_identite}[elements][information_identite]
        Click    ${fiche_identite}[elements][sante]
        Click    ${fiche_identite}[elements][scolarite]
        Click    ${fiche_identite}[elements][loisirs]
        Click    ${fiche_identite}[elements][haut_de_page]
        Verification Libelles    ${List_Textes}    ${fiche_identite}[elements]
    END
    IF    '${profil}' == 'DeptManager' or '${profil}' == 'Officer'
        Wait For Elements State    ${profil_enfant}[elements][fiche_identite]    Enabled
        Click    ${profil_enfant}[elements][fiche_identite]
        Click    ${fiche_identite}[elements][information_identite]
        Verification Libelles    ${List_Textes}    ${fiche_identite}[elements]
    END
    Comment    Pointer sur la section Santé si valorisee et affichage de la PopUP
    IF    '${sante}' == 'Sante'
        Click    ${popup_sante}[elements][modifier]
        Click    ${popup_sante}[elements][annuler]
    END
    Comment    Pointer sur la section Scolarité si valorisee et affichage de la PopUP
    IF    '${scolarite}' == 'Scolarite'
        Click    ${popup_scolarite}[elements][modifier]
        Click    ${popup_scolarite}[elements][annuler]
    END
    Comment    Pointer sur la section Loisirs si valorisee et affichage de la PopUP
    IF    '${loisirs}' == 'Loisirs'
        Click    ${popup_loisirs}[elements][modifier]
        Click    ${popup_loisirs}[elements][annuler]
    END

Page Famille
    [Arguments]    ${profil}    ${Popup_famille}    ${Lien_Famille}    ${Input_Famille}    ${List_Famille}    ${List_Fratrie}    ${List_Membres}
    [Documentation]    Affichage : Page Famille par profil :
    ...    - {profil} : Profil
    ...    - {Popup_famille} : Pour afficher la PopUP famille
    ...    - {Lien_Famille} : Lien familiale, valeur dans la liste
    ...    - {Input_Famille} : Données input à saisir / modifier
    ...    - {List_Famille} : Liste des textes à vérifier tab Famille
    ...    - {List_Fratrie} : Liste des textes à vérifier tab Fratrie
    ...    - {List_Membres} : Liste des textes à vérifier tab Membres
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Family' or '${profil}' == 'Family_Assistant' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'DeptManager' or '${profil}' == 'Officer' or '${profil}' == 'Enfant'
        Click    ${profil_enfant}[elements][famille]
        Wait For Elements State    ${famille}[elements][famille_section]    enabled
        Wait For Elements State    ${famille}[elements][fratrie_section]    enabled
        Wait For Elements State    ${famille}[elements][membres_section]    enabled
        Click    ${famille}[elements][famille_section]
        Click    ${famille}[elements][fratrie_section]
        Click    ${famille}[elements][membres_section]
        Verification Text By TextValue    ${List_Famille}    ${famille}[elements][tab_famille]
        Verification Text By TextValue    ${List_Fratrie}    ${famille}[elements][tab_fratrie]
        Verification Text By TextValue    ${List_Membres}    ${famille}[elements][tab_membres]
    END
    Comment    Affichage de la PopUP si valorisee pour le profil
    IF    '${Popup_famille}' == 'Famille'
        Popup Famille    ${profil}    ${Lien_Famille}    ${Input_Famille}
    END

Page Portrait
    [Arguments]    ${profil}
    [Documentation]    Affichage : Page Peronnalite par profil :
    ...    - {profil} : Profil
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Family' or '${profil}' == 'Family_Assistant' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'DeptManager' or '${profil}' == 'Officer' or '${profil}' == 'Enfant'
        Click    ${profil_enfant}[elements][portrait]
    END

Page Habitudes
    [Arguments]    ${profil}
    [Documentation]    Affichage : Page Habitudes par profil :
    ...    - {profil} : Profil
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Family' or '${profil}' == 'Family_Assistant' or \ '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'DeptManager' or '${profil}' == 'Officer'
        Click    ${profil_enfant}[elements][habitudes]
    END

Page Parcours
    [Arguments]    ${profil}    ${search}
    [Documentation]    Affichage : Page Parcours par profil :
    ...    - {profil} : Profil
    ...    - {search} : Critère de recherche
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Family' or '${profil}' == 'Family_Assistant' or \ '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'DeptManager' or '${profil}' == 'Officer' or '${profil}' == 'Enfant'
        Click    ${profil_enfant}[elements][parcours]
        Comment    Click    ${parcours}[elements][filtre_age]
        Comment    Click    ${parcours}[elements][filtre_categorie]
        Comment    Type Text    ${parcours}[elements][filtre_recherche_input]    ${search}
        Comment    Click    ${parcours}[elements][ajouter_date]
    END

Page Documents
    [Arguments]    ${profil}    ${cadre1}    ${input_param}
    [Documentation]    Affichage Page Documents :
    ...    - {profil} : Profil (AdminManager , Referent)
    ...    - {cadre1} : Nom du cadre à traiter
    ...    - {input_param} : Liste de paramètres (nom document)
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent'
        Wait For Elements State    ${menu_burger}[elements][documents]    visible
        Click    ${menu_burger}[elements][documents]
        Click    ${documents}[elements][administratif]
    END
    Comment    Variables du cadre a selectionner avec type de fichier
    IF    '${cadre1}' == 'Administratif'
        ${Cadre_sel}    Set Variable    cadre_administratif
        ${type_doc}    Set Variable    acte
    END
    Comment    Variables du cadre a selectionne avec type de fichier
    IF    '${cadre1}' == 'Autre'
        ${Cadre_sel}    Set Variable    cadre_administratif
        ${type_doc}    Set Variable    importer_admin
    END
    Comment    Alimenter le cadre selectionne
    IF    '${cadre1}' == 'Administratif'
        Comment    Passer en revue les onglets
        Click    ${documents}[elements][administratif]
        Click    ${documents}[elements][ase]
        Click    ${documents}[elements][juridique]
        Comment    Restriction par profil
        IF    '${profil}' == 'Referent'
            Click    ${documents}[elements][sante]
        END
        Click    ${documents}[elements][scolarite]
        Click    ${documents}[elements][autres]
        Comment    Bouton import Doc, ajout du doc
        Click    ${documents}[elements][${Cadre_sel}][${type_doc}]
        ${Path}    Join Path    ${ROOT_PATH}${/}DATA${/}web${/}uploads${/}${input_param}[doc_name]
        ${Path}    Normalize Path    ${Path}
        Upload File By Selector    ${documents}[elements][${Cadre_sel}][fichiers]    ${Path}
        Click    ${documents}[elements][${Cadre_sel}][importer]
        Click    ${documents}[elements][${Cadre_sel}][tout]
    END
    IF    '${cadre1}' == 'Autre'
        Comment    Bouton import principal Cadre Administratif, ajout du doc
        Click    ${documents}[elements][${Cadre_sel}][${type_doc}]
        ${Path}    Join Path    ${ROOT_PATH}${/}DATA${/}web${/}uploads${/}${input_param}[doc_name]
        ${Path}    Normalize Path    ${Path}
        Upload File By Selector    ${documents}[elements][${Cadre_sel}][fichiers]    ${Path}
        Click    ${documents}[elements][${Cadre_sel}][importer]
        Click    ${documents}[elements][${Cadre_sel}][tout]
        Comment    Renommer le doc
        Wait For Elements State    ${documents}[elements][${Cadre_sel}][doc_1]    enabled
        Click    ${documents}[elements][${Cadre_sel}][doc_1]
        Click    ${documents}[elements][${Cadre_sel}][doc_renommer]
        Type Text    ${documents}[elements][${Cadre_sel}][doc_name_input]    ${input_param}[doc_name1]
        Click    ${documents}[elements][${Cadre_sel}][doc_enregistrer]
        Click    ${documents}[elements][${Cadre_sel}][tout]
    END

Page Souvenirs
    [Arguments]    ${profil}    ${Album}    ${Input_PhotoName}    ${Input_Album}    ${Input_Album_Rename}    ${Input_Photo}    ${List_Textes}
    [Documentation]    Affichage Page Souvenirs :
    ...    - {profil} : Profil Referent)
    ...    - {Input_PhotoName} : Données paramètres (nom du fichier photo)
    ...    - {Album} : Creation nouvel ablum
    ...    - {Input_Album} : List input album
    ...    - {Input_Album_Rename} : Nom album à renommer
    ...    - {Input_Photo} : List input photo
    ...    - {List_Textes} : Liste des valeurs à vérifier après délplacement de photo
    Comment    Affichage selon profil
    IF    '${profil}' == 'Referent'
        Click    ${menu_burger}[elements][souvenirs]
    END
    IF    '${Album}' == 'Album'
        Click    ${souvenirs}[elements][mes_albums]
        Comment    Creer album
        Click    ${souvenirs}[elements][creer]
        Click    ${souvenirs}[elements][annuler]
        Click    ${souvenirs}[elements][creer]
        Type Text    ${souvenirs}[elements][album_input]    ${Input_Album}
        Click    ${souvenirs}[elements][album_creer]
        Comment    Verifier presence bouton creer nouvel album
        Click    ${souvenirs}[elements][creer]
        Click    ${souvenirs}[elements][annuler]
        Comment    Verifier presence bouton supprimer et annuler la suppression
        Click    ${souvenirs}[elements][album][album_menu]
        Click    ${souvenirs}[elements][album][menu_supprimer]
        Click    ${souvenirs}[elements][album][annuler]
        Comment    Ouvrir l album
        ${locator}    Replace String    ${souvenirs}[elements][album][album_nouveau]    999    ${Input_Album}    count=1
        Click    ${locator}
        Comment    Ajouter une photo
        Click    ${souvenirs}[elements][album][album_ajouter]
        ${Path}    Join Path    ${ROOT_PATH}${/}DATA${/}web${/}uploads${/}${Input_PhotoName}
        ${Path}    Normalize Path    ${Path}
        Upload File By Selector    ${souvenirs}[elements][album][album_fichiers_importer]    ${Path}
        Click    ${souvenirs}[elements][album][album_importer]
    END
    Comment    Second parametre valorise alors faire les actions ci-dessous
    IF    '${Input_Album_Rename}' != 'None'
        Comment    Modifier la photo
        ${is_displayed}    Run Keyword And Return Status    Wait For Elements State    ${souvenirs}[elements][photo][photo_view]    state=visible    timeout=10 s
        Click    ${souvenirs}[elements][photo][photo_1]
        Click    ${souvenirs}[elements][photo][photo_modifier]
        InputTypeText    None    ${souvenirs}[elements][photo]    ${Input_Photo}
        Click    ${souvenirs}[elements][photo][photo_enregistrer]
        Click    ${souvenirs}[elements][lien_retour]
        Comment    Deplacer la photo
        Click    ${souvenirs}[elements][photo][photo_1]
        Click    ${souvenirs}[elements][photo][photo_menu]
        Click    ${souvenirs}[elements][photo][photo_deplacer]
        Click    ${souvenirs}[elements][photo][photo_select_album]
        Click    ${souvenirs}[elements][photo][photo_deplacer_confirmer]
        Comment    Renommer l album
        Click    //div >> img[alt='Empty album'] >> nth=0
        Click    ${souvenirs}[elements][album][album_renommer]
        Type Text    ${souvenirs}[elements][album][album_name_input]    ${Input_Album_Rename}
        Click    ${souvenirs}[elements][album][album_importer]
        Comment    Retour page principale
        Click    ${souvenirs}[elements][album][lien_retour]
        Comment    Verification deplacement
        Verification Text By TextValue    ${List_Textes}    ${souvenirs}[elements]
    END

Popup Famille
    [Arguments]    ${profil}    ${SelectList}    ${input_famille}
    [Documentation]    Affichage : PopUP Famille par profil :
    ...    - {profil} : Profil
    ...    - {SelectList} : Valeur à saisir dans la liste
    ...    - \ {input_famille} : Données famille à modifier / saisir
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'Officer' or '${profil}' == 'Family_Assistant'
        Wait For Elements State    ${popup_famille}[elements][modifier]    enabled
        Click    ${popup_famille}[elements][modifier]
        Comment    ${is_displayed}    Run Keyword And Return Status    Wait For Elements State    ${menu_burger}[elements][open]    state=visible    timeout=2 s
        ${Staus}    Run Keyword And Return Status    Get Element States    ${popup_famille}[elements][ajouter]    contains    enabled
        IF    ${Staus}    Click    ${popup_famille}[elements][ajouter]
        Comment    Ajouter un nouveau membre
        Comment    Sisir les chmpas input à modifier si pas vide
        InputTypeText    None    ${popup_famille}[elements]    ${input_famille}
        Comment    Saisir une valeur dans la liste
        Select Options By    ${popup_famille}[elements][lien_input_list]    text    ${SelectList}
        Click    ${popup_famille}[elements][lien_input_list]
        Click    ${popup_famille}[elements][enregistrer]
    END

Popup Sante
    [Arguments]    ${profil}    ${SelectList}    ${input_medical_input}    ${input_medical_list}    ${input_medecin}    ${input_suivi_med}
    [Documentation]    Affichage PopUP Santé par profil :
    ...    - {profil} : En fonction du profil
    ...    - {SelectList} : Item à sélectionner dans la list
    ...    - {input_medical_input} : Données des champs input onglet 1
    ...    - {input_medical_list} : Données des champs input onglet 1 type liste
    ...    - {input_medecin} : Données des champs input onglet 2
    ...    - {input_suivi_med} : Données des champs input onglet 3
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'Officer' or '${profil}' == 'Family_Assistant'
        Wait For Elements State    ${popup_sante}[elements][modifier]    enabled
        Comment    Click modifier pour afficher le PopUP
        Click    ${popup_sante}[elements][modifier]
        Comment    Afficher le premier onglet
        Click    ${popup_sante}[elements][tab_profil_medical][profil_medical]
        Comment    Sisir les chmpas input à modifier si pas vide
        InputTypeText    None    ${popup_sante}[elements][tab_profil_medical]    ${input_medical_input}
        Comment    Afficher le second onglet
        Comment    Sisir les chmpas input à modifier si pas vide type list
        InputTypeText    Enter    ${popup_sante}[elements][tab_profil_medical]    ${input_medical_list}
        Click    ${popup_sante}[elements][tab_profil_medecin][profil_medecin]
        Comment    Sisir les chmpas input à modifier si pas vide
        InputTypeText    None    ${popup_sante}[elements][tab_profil_medecin]    ${input_medecin}
        Comment    Afficher le 3eme onglet
        Click    ${popup_sante}[elements][tab_profil_suivi_med][profil_suivi_med]
        Comment    Clicker pour ajouter un nouveau suivi
        Click    ${popup_sante}[elements][tab_profil_suivi_med][suivi_add]
        Comment    Click    ${popup_sante}[elements][tab_profil_suivi_med][suivi_nouveau]
        Comment    Sisir les chmpas input à modifier si pas vide
        InputTypeText    None    ${popup_sante}[elements][tab_profil_suivi_med]    ${input_suivi_med}
        Select Options By    ${popup_sante}[elements][tab_profil_suivi_med][suvi_specialiste_list]    text    ${SelectList}
        Click    ${popup_sante}[elements][tab_profil_suivi_med][suvi_specialiste_list]
        Comment    Enregistrer les modifs
        Click    ${popup_sante}[elements][enregistrer]
    END

Popup Scolarite
    [Arguments]    ${profil}    ${SelectList1}    ${SelectList2}    ${input_etab}    ${input_etab_list}    ${input_periscolaire}    ${input_membres}
    [Documentation]    Affichage PopUP Santé par profil :
    ...    - {profil} : En fonction du profil
    ...    - {SelectList1} , {SelectList2} \ : Item à sélectionner dans les listes de la Popup
    ...    - {input_etab} : Données des champs input onglet 1
    ...    - {input_etab_list} : Données des champs input onglet 1 type liste
    ...    - {input_periscolaire} : Données des champs input onglet 2
    ...    - {input_membres} : Données des champs input onglet 3
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'Officer' or '${profil}' == 'Family_Assistant'
        Wait For Elements State    ${popup_scolarite}[elements][modifier]    enabled
        Comment    Click modifier pour afficher le PopUP
        Click    ${popup_scolarite}[elements][modifier]
        Comment    Selectionner l'année scolaire'
        Click    ${popup_scolarite}[elements][annee_scolaire]
        Comment    Afficher le premier onglet
        Click    ${popup_scolarite}[elements][tab_etablissement][etablissement]
        Comment    Sisir les chmpas input à modifier si pas vide
        InputTypeText    None    ${popup_scolarite}[elements][tab_etablissement]    ${input_etab}
        InputTypeText    Enter    ${popup_scolarite}[elements][tab_etablissement]    ${input_etab_list}
        Select Options By    ${popup_scolarite}[elements][tab_etablissement][classe_list]    text    ${SelectList1}
        Click    ${popup_scolarite}[elements][tab_etablissement][classe_list]
        Comment    Afficher le second onglet
        Click    ${popup_scolarite}[elements][tab_periscolaire][periscolaire]
        Comment    Sisir les chmpas input à modifier si pas vide
        Click    ${popup_scolarite}[elements][tab_periscolaire][cantine_lundi]
        Click    ${popup_scolarite}[elements][tab_periscolaire][attendance_vendredi]
        Comment    InputTypeText    ${popup_scolarite}[elements][tab_periscolaire]    ${input_periscolaire}
        Comment    Afficher le 3eme onglet
        Click    ${popup_scolarite}[elements][tab_membres][membres]
        Comment    Clicker pour ajouter un nouveau membre
        Click    ${popup_scolarite}[elements][tab_membres][membres_add]
        Comment    Click    ${popup_scolarite}[elements][tab_membres][membres_nouveau]
        Comment    Sisir les chmpas input à modifier si pas vide
        InputTypeText    None    ${popup_scolarite}[elements][tab_membres]    ${input_membres}
        Select Options By    ${popup_scolarite}[elements][tab_membres][membres_fonction_list]    text    ${SelectList2}
        Click    ${popup_scolarite}[elements][tab_membres][membres_fonction_list]
        Comment    Enregistrer les modifs
        Click    ${popup_scolarite}[elements][enregistrer]
    END

Popup Loisirs
    [Arguments]    ${profil}    ${input_loisirs}    ${input_loisirs_list}
    [Documentation]    Affichage PopUP Santé par profil :
    ...    - {profil} : En fonction du profil
    ...    - {input_loisirs} : Données des champs input
    ...    - {input_loisirs_list} : Données des champs input type liste
    Comment    Affichage selon profil
    IF    '${profil}' == 'AdminManager' or '${profil}' == 'Referent' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'Officer' or '${profil}' == 'Family_Assistant'
        Wait For Elements State    ${popup_loisirs}[elements][modifier]    enabled
        Comment    Click modifier pour afficher le PopUP
        Click    ${popup_loisirs}[elements][modifier]
        Comment    Selectionner l'onglet
        Comment    Click    ${popup_loisirs}[elements][nouveau]
        Comment    Sisir les chmpas input à modifier si pas vide
        InputTypeText    None    ${popup_loisirs}[elements]    ${input_loisirs}
        InputTypeText    Enter    ${popup_loisirs}[elements]    ${input_loisirs_list}
        Comment    Enregistrer les modifs
        Click    ${popup_loisirs}[elements][enregistrer]
    END

Page Portraits
    [Arguments]    ${profil}    ${centre_interet}    ${List_Textes_couleur_animal}  ${Libelle_couleur}   ${List_Textes_alimentation}   ${Libelle_alimentation}    ${List_Textes_divertissement}    ${Libelle_divertissement}
    [Documentation]    Affichage : Page Portraits par profil :
    ...    - {profil} : Profil
    ...    - {centre_interet} : Pour afficher la PopUP centre d'interet
    ...    - {List_Textes} : liste des textes à vérifier sur la page
    IF    '${profil}' == 'Enfant'
        Wait For Page To Be Loaded
        Wait For Elements State    ${profil_enfant}[elements][portrait]    Enabled
        Click    ${profil_enfant}[elements][portrait]
        Click    ${popup_interets}[elements][modifier]
        # Cliquer sur l'onglet couleur et animal
        Click    ${popup_interets}[elements][couleur_animal][tab]
        # Passer directement le dictionnaire existant
        InputTypeText    Enter    ${popup_interets}[elements][couleur_animal]    ${List_Textes_couleur_animal}
        Verification Libelles    ${Libelle_couleur}      ${popup_interets}[elements][couleur_animal]
        Click    ${popup_interets}[elements][alimentation][tab]
        InputTypeText    Enter    ${popup_interets}[elements][alimentation]    ${List_Textes_alimentation}
        Verification Libelles    ${Libelle_alimentation}      ${popup_interets}[elements][alimentation]
        Click    ${popup_interets}[elements][divertissement][tab]
        InputTypeText    Enter    ${popup_interets}[elements][divertissement]    ${List_Textes_divertissement}
        Verification Libelles    ${Libelle_divertissement}      ${popup_interets}[elements][divertissement]
        Click   ${popup_interets}[elements][enregistrer]
    END
    IF      '${profil}' == 'Referent' or '${profil}' == 'Family' or '${profil}' == 'Family_Assistant' or '${profil}' == 'Educator' or '${profil}' == 'Supervisor' or '${profil}' == 'DeptManager' or '${profil}' == 'Officer'
            Wait For Page To Be Loaded
            Verification Text By TextValue   ${List_Textes_couleur_animal}
            ...    ${carte_interets_displayed}[elements][couleur_animal]
            Verification Text By TextValue   ${List_Textes_alimentation}
            ...    ${carte_interets_displayed}[elements][alimentation]
            Verification Text By TextValue   ${List_Textes_divertissement}
            ...    ${carte_interets_displayed}[elements][divertissement]
            Element Should Not Exist
            ...    id=editCenterOfInterestButton
    END
    IF    '${profil}' == 'clear'
        # Sleep  0.2s
        Wait For Page To Be Loaded
        Wait For Elements State    ${profil_enfant}[elements][portrait]    enabled
        Click    ${profil_enfant}[elements][portrait]
        Wait For Elements State    ${popup_interets}[elements][modifier]    Enabled
        Click    ${popup_interets}[elements][modifier]
        # Pour l'onglet couleur et animal (champs texte simples)
        CleanCenterOfInterestTab    tab-couleurEtAnimal-btn    ${EMPTY}    Color,Animal
        # Pour l'onglet divertissement (champs avec tags)
        CleanCenterOfInterestTab    tab-divertissement-btn    Music,Serie,Book,Hobby
        # Pour l'onglet alimentation (champs avec tags)
        CleanCenterOfInterestTab    tab-alimentation-btn    Food,DislikedFood
        Click   ${popup_interets}[elements][enregistrer]
    END

# Page Habitudes De Vie
#     [Arguments]    ${profil}    ${Caractère_enfant}     ${texte_caractere}     ${Sommeil}   ${texte_sommeil}    ${Hygiène}  ${texte_hygiene}   ${Repas}     ${texte_repas}    ${List_Textes}
#     [Documentation]    Affichage : Page Habitudes de Vie par profil :
#     ...  - {profil} : Profil
#     ...  - {Caractère_de_l'enfant} : Pour afficher la PopUP caractère de l'enfant
#     ...  - {Sommeil} : Pour afficher la PopUP sommeil
#     ...  - {Hygiène} : Pour afficher la PopUP hygiène
#     ...  - {Repas} : Pour afficher la PopUP repas
#     ...  - {List_Textes} : liste des textes à vérifier sur la page
#     Comment    Affichage selon profil tuteur assistant famille Educateur Referent ASE Officer juste ca en profil
#     IF    '${profil}' == 'Referent' or '${profil}' == 'Family' or '${profil}' == 'Family_Assistant' or '${profil}' == 'Educator' or '${profil}' == 'Officer'
#         Wait For Elements State    ${habitudes}[elements][habitudes]    Enabled
#         Click    ${habitudes}[elements][habitudes]
#         Verification Libelles    ${List_Textes}    ${habitudes}[elements]
#         IF    '${Caractère_enfant}' == 'Caractère_enfant'
#             Wait For Elements State    ${popup_caractere_enfant}[elements][modifier]   Enabled
#             # Click    ${popup_caractere_enfant}[elements][modifier]
#             Modifier Section Caractere    ${texte_caractere}    ${popup_caractere_enfant}[elements]   id=${popup_caractere_enfant}[elements][modifier]   id_save=${popup_caractere_enfant}[elements][enregistrer]
#             Click    //button[@id='modal-close-btn']
#         END
#         IF    '${Sommeil}' == 'Sommeil'
#             Wait For Elements State    ${popup_sommeil}[elements][modifier]   Enabled
#             Modifier Section Caractere    ${texte_sommeil}    ${popup_sommeil}[elements]   id=${popup_sommeil}[elements][modifier]  id_save=${popup_sommeil}[elements][enregistrer]
#             Click    //button[@id='modal-close-btn']
#         END
#     END

Tester Profil
    [Arguments]    ${profil_type}    ${credentials}    ${profil_textes}    ${portrait_type}    ${tab1_textes}    ${tab1}    ${tab2_textes}    ${tab2}    ${tab3_textes}    ${tab3}   ${a_ENV}
    IHM Test SetUp    Dev
    KC Login    ${credentials}
    # Gestion spécifique selon le type de profil
    IF    '${profil_type}' == 'Enfant' or '${profil_type}' == 'clear'
        Wait For Elements State    ${profil_enfant}[elements][espace_enfant_0]    Enabled
        ${locator}    ReturnID    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
        Page Accueil    Enfant    None    ${locator}    ${None}    ${None}    ${profil_textes}
    ELSE IF    '${profil_type}' == 'Referent'
        Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
        ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
        Page Accueil    Referent    ${locator}    ${locator}    7    None    ${None}
        Click   //button[@id='personnaliteNavItem']
    ELSE IF    '${profil_type}' == 'Family'
        Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
        ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
        Page Accueil    Family    ${locator}    ${locator}    4    None    ${None}
        Click   //button[@id='personnaliteNavItem']
    ELSE IF    '${profil_type}' == 'Family_Assistant'
        Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
        ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
        Page Accueil    Family_Assistant    ${locator}    ${locator}    1    None    ${None}
        Click   //button[@id='personnaliteNavItem']
    ELSE IF    '${profil_type}' == 'Educator' or '${profil_type}' == 'Officer'
        # Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
        # ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    0
        Rechercher Un Enfant    Louis
        Click   ${page_accueil}[elements][lien_enfant_0]
        Wait For Elements State    ${profil_enfant}[elements][espace_enfant_0]    Enabled
        ${locator}    ReturnID    ${profil_enfant}[elements][espace_enfant_0]    nom_enfant=Louis
        Click    ${profil_enfant}[elements][espace_enfant_0]
        Click   //button[@id='personnaliteNavItem']
    ELSE IF    '${profil_type}' == 'Supervisor'
        Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
        ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Louis
        Page Accueil    Supervisor    ${locator}    ${locator}    3    None    ${None}
        Click   //button[@id='personnaliteNavItem']
    ELSE IF    '${profil_type}' == 'DeptManager'
        Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
        ${locator}    ReturnID    ${page_accueil}[elements][button_espace]    nom_enfant=Loui
        Page Accueil    DeptManager    ${locator}    ${locator}    1    None    ${None}
        Click   //button[@id='personnaliteNavItem']
    END
    # Partie commune - Page Portraits
    Page Portraits    ${profil_type}    ${portrait_type}    ${tab1_textes}    ${tab1}    ${tab2_textes}    ${tab2}    ${tab3_textes}    ${tab3}
    Deconnecter
