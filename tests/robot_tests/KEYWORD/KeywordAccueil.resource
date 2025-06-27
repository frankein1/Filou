*** Settings ***
Documentation       Keywords transverses :
...                 - Gestion des écrans IHM

Library             Collections
Library             OperatingSystem
Resource            ../resources/common/Keywords.resource
Resource            ../KEYWORD/ase_pages.robot


*** Keywords ***
# Keywords principaux pour la page d'accueil
Ouvrir Page Accueil
    [Documentation]    Ouvre la page d'accueil et attend qu'elle soit chargée
    [Arguments]    ${page}
    Wait For Elements State    ${page}    Enabled

Accéder Espace Enfant
    [Documentation]    Accède à l'espace enfant depuis la page d'accueil
    [Arguments]    ${page_enfant}   ${nom_enfant}
    Click    ${profil_enfant}[elements][acceuil_icon]
    Wait For Elements State    ${page_enfant}    Enabled
    ${locator}    ReturnID    ${page_enfant}    ${nom_enfant}
    Click    ${locator}

Vérifier Nombre Boutons
    [Documentation]    Vérifie le nombre de boutons présents sur la page
    [Arguments]    ${nombre_attendu}
    Browser.Get Element Count    ${page_accueil}[elements][button_espace]    ==    ${nombre_attendu}

Vérifier Données Accueil
    [Documentation]    Vérifie les données sur la page d'accueil
    [Arguments]    ${Check_Accueil}    ${Libelles_Accueil}
    Verification Text By TextValue    ${Check_Accueil}    ${page_accueil}[elements]
    Verification Libelles    ${Libelles_Accueil}    ${page_accueil}[elements]

Naviguer Vers Page
    [Documentation]    Navigue vers une page spécifiée
    [Arguments]    ${page}
    Click    ${page}

Vérifier Profil Enfant
    [Documentation]    Vérifie les libellés sur l'espace enfant
    [Arguments]    ${Libelles_Enfant}
    Click    ${profil_enfant}[elements][accueil]
    Verification Libelles    ${Libelles_Enfant}    ${profil_enfant}[elements]

Vérifier Et Naviguer Pagination
    [Documentation]    Vérifie et navigue à travers la pagination si elle existe
    [Arguments]    ${Check_Accueil}    ${Libelles_Accueil}
    ${class}    Browser.Get Attribute    ${page_accueil}[elements][pages]    class
    IF    '${class}' != 'page-item'    RETURN

    # Navigation entre les pages
    Click    ${page_accueil}[elements][next_page]
    Click    ${page_accueil}[elements][page_2]
    Click    ${page_accueil}[elements][prev_page]
    Click    ${page_accueil}[elements][page_1]

    # Vérification des données après navigation
    Vérifier Données Accueil    ${Check_Accueil}    ${Libelles_Accueil}

# Keyword de compatibilité pour les scripts existants

Vérifier Données Après Recherche TEST
    [Documentation]    Vérifie les données d'un enfant spécifique après recherche en utilisant un dictionnaire de valeurs attendues
    [Arguments]    ${nom_enfant}    ${expected_data}
    
    # Rechercher l'enfant
    ${count}=    Rechercher Un Enfant    ${nom_enfant}
    
    # Vérifier qu'un seul enfant a été trouvé
    Should Be Equal As Integers    ${count}    1    Nombre incorrect d'enfants trouvés
    
    # Vérifier chaque donnée attendue dans le dictionnaire
    FOR    ${key}    ${value}    IN    &{expected_data}
        # Déterminer l'index de colonne en fonction de la clé
        ${column_index}=    Set Variable If
        ...    "${key}" == "ville"    5
        ...    "${key}" == "referent"    4
        ...    # Ajouter d'autres colonnes au besoin
        ...    0
        
        # Vérifier que la clé correspond à une colonne connue
        Should Not Be Equal    ${column_index}    0    La clé '${key}' ne correspond à aucune colonne connue
        
        # Vérifier la valeur
        ${actual_text}=    Get Text    xpath=//tbody/tr[1]/td[${column_index}]
        
        # Pour certaines colonnes, on vérifie avec "Should Contain", pour d'autres avec "Should Be Equal"
        IF    "${key}" == "referent"
            Should Contain    ${actual_text}    ${value}    La valeur de ${key} ne correspond pas
        ELSE
            Should Be Equal    ${actual_text}    ${value}    La valeur de ${key} ne correspond pas
        END
    END

# Page Accueil
#     [Documentation]    Version compatible avec l'ancien code - Appelle les nouveaux keywords modulaires
#     [Arguments]
#     ...    ${profil}
#     ...    ${page}
#     ...    ${page_enfant}
#     ...    ${Check_Accueil}
#     ...    ${Libelles_Accueil}
#     ...    ${Libelles_Enfant}

#     # Pour les profils de type famille (Referent, Family, Family_Assistant, Educator, Supervisor)
#     ${est_famille}    Evaluate    '${profil}' in ['Referent', 'Family', 'Family_Assistant', 'Educator', 'Supervisor']
#     IF    ${est_famille}
#         Traiter Accueil Famille    ${page}    ${page_enfant}    ${Check_Accueil}
#     END

#     # Pour les profils de type manager (AdminManager, Officer, DeptManager)
#     ${est_manager}    Evaluate    '${profil}' in ['AdminManager', 'Officer', 'DeptManager']
#     IF    ${est_manager}
#         Traiter Accueil Manager    ${page}    ${page_enfant}    ${Check_Accueil}    ${Libelles_Accueil}
#     END

#     # Pour le profil enfant
#     IF    '${profil}' == 'Enfant'
#         Traiter Accueil Enfant    ${page_enfant}    ${Libelles_Enfant}
#     END

# Nouveaux keywords pour traiter les différents types de profils

Traiter Accueil Famille
    [Documentation]    Gère l'affichage pour les profils de type famille
    [Arguments]    ${page}    ${page_enfant}    ${Check_Accueil}    ${nom_enfant}

    Ouvrir Page Accueil    ${page}
    Vérifier Nombre Boutons    ${Check_Accueil}
    Naviguer Vers Page    ${page}
    Accéder Espace Enfant    ${page_enfant}      nom_enfant=Louis

Traiter Accueil Manager
    [Documentation]    Gère l'affichage pour les profils de type manager
    [Arguments]    ${page}    ${page_enfant}    ${Check_Accueil}    ${Libelles_Accueil}

    Vérifier Données Après Recherche    Louis    Nice    Alice Lemoine
    Vérifier Données Accueil    ${Check_Accueil}    ${Libelles_Accueil}
    Vérifier Et Naviguer Pagination    ${Check_Accueil}    ${Libelles_Accueil}
    Naviguer Vers Page    ${page}
    Naviguer Vers Page    ${page_enfant}

Traiter Accueil Enfant
    [Documentation]    Gère l'affichage pour le profil enfant
    [Arguments]    ${page_enfant}    ${Libelles_Enfant}

    Vérifier Profil Enfant    ${Libelles_Enfant}
    Naviguer Vers Page    ${page_enfant}

Vérification Du Titre De La Page
    [Documentation]    Vérifie le titre de la page, gère l'absence de headerTitle
    [Arguments]    ${expected_title}    ${page_name}

    IF    "${page_name}" == "accueil_link"
        Take Screenshot
        ${actual_title}=    Get Text    id=userFirstNameIdentite
        Should Be Equal As Strings    ${actual_title}    ${expected_title}
        ...    msg=Le titre de la page devrait être '${expected_title}' mais est '${actual_title}'
    ELSE
        ${element_exists}=    Run Keyword And Return Status  Wait For Elements State    id=headerTitle    visible    timeout=1s
        IF    ${element_exists}
            Wait For Elements State    id=headerTitle    visible    timeout=1s
            Wait For Page To Be Loaded
            ${actual_title}=    Get Text    id=headerTitle
            Should Be Equal As Strings    ${actual_title}    ${expected_title}
            ...    msg=Le titre de la page devrait être '${expected_title}' mais est '${actual_title}'
        ELSE
            Log    L'élément headerTitle n'est pas présent sur cette page.
        END
    END
Vérification Du Titre De La Page Pour Profil
    [Documentation]    Vérifie les titres de pages pour un rôle donné
    [Arguments]    ${pages_and_titles}    ${menu_navigation_links}

    FOR    ${page_name}    ${expected_title}    IN    &{pages_and_titles}
        ${selector}=    Get From Dictionary    ${menu_navigation_links}[elements]    ${page_name}
        
        ${is_visible}=    Run Keyword And Return Status    
        ...    Wait For Elements State    ${selector}    visible    timeout=1s
        
        IF    ${is_visible}
            Log    Navigation vers la page: ${page_name}
            Wait For Elements State    ${selector}    visible    timeout=1s
            Click    ${selector}
            Vérification Du Titre De La Page    ${expected_title}    ${page_name}
        ELSE
            Log    L'élément ${selector} n'est pas visible.
        END
    END
