*** Settings ***
Documentation       Autres Keywords transverses

Library             Collections
Library             String
Resource            ../../resources/web/ihm_technical.resource


*** Keywords ***
InputTypeText
    [Documentation]    Saisir les champs INPUT pour un écran :
    ...    - {PressKey} \ : Ajoute un Press Key si valeur differente de None
    ...    - {Locator} : Liste des locators des champs input à parcourir
    ...    - {ListInput} \ : Saisir le text depuis la liste input, si le champ concerné est non vide
    [Arguments]    ${PressKey}    ${Locator}    ${ListInput}
    Comment    Lire les keys de la liste des input text
    @{ListKey}    Get Dictionary Keys    ${ListInput}    sort_keys=False
    Comment    initialiser l index pour les elements en doublons, ils doivent se suivrent dans la liste
    ${Ind}    Set Variable    0
    ${Current_Key}    Set Variable    ${EMPTY}
    Comment    Boucle sur toutes les cléfs
    FOR    ${EachItem}    IN    @{ListKey}
        IF    '${Current_Key}' != '${EachItem}'
            Comment    Remettre a zero l index la sequence des doublons dans la liste est rompue
            ${Ind}    Set Variable    0
            ${Current_Key}    Set Variable    ${EachItem}
        END
        Comment    Lire la valeur de la cléf
        ${Value}    Get From Dictionary    ${ListInput}    ${EachItem}
        Log    ${EachItem} , ${Value}
        Comment    Si la valeur est non vide, alors saisir le texte dans le champ
        IF    "${Value}" != "''"
            ${Nb}    Browser.Get Element Count    ${Locator}[${EachItem}]
            Comment    For mutiples elements, select first element
            IF    ${Nb} > 1
                ${elements}    Browser.Get Elements    ${Locator}[${EachItem}]
                ${elem}    Get From List    ${elements}    ${Ind}
                ${Ind}    Evaluate    ${Ind} + 1
            ELSE
                ${elem}    Set Variable    ${Locator}[${EachItem}]
                Comment    Remettre a zero l index la sequence des doublons dans la liste est rompue
                ${Ind}    Set Variable    0
            END
            Comment    Saisir la valeur non vide trouvée dans le champ input équivalent
            Type Text    ${elem}    ${Value}
            IF    '${PressKey}' \ != 'None'
                Press Keys    ${elem}    ${PressKey}
            END
        END
    END

# InputTypeSmartText
#    [Documentation]    Saisir différents types de champs en identifiant le type avec un préfixe dans la clé :
#    ...    - Utiliser préfixe "select_" pour les listes déroulantes
#    ...    - Utiliser préfixe "radio_" pour les boutons radio
#    ...    - Utiliser préfixe "check_" pour les cases à cocher
#    ...    - Sans préfixe, champ texte par défaut
#    ...    - {PressKey} : Ajoute un Press Key si valeur differente de None
#    ...    - {Locator} : Liste des locators des champs à parcourir
#    ...    - {ListInput} : Valeurs à saisir/sélectionner pour chaque champ
#    [Arguments]    ${PressKey}    ${Locator}    ${ListInput}

#    @{ListKey}=    Get Dictionary Keys    ${ListInput}    sort_keys=False
#    ${Ind}=    Set Variable    0
#    ${Current_Key}=    Set Variable    ${EMPTY}

#    FOR    ${EachItem}    IN    @{ListKey}
#    IF    '${Current_Key}' != '${EachItem}'
#    ${Ind}=    Set Variable    0
#    ${Current_Key}=    Set Variable    ${EachItem}
#    END

#    ${Value}=    Get From Dictionary    ${ListInput}    ${EachItem}
#    Log    ${EachItem} , ${Value}

#    IF    "${Value}" != "''"
#    # Déterminer le type d'élément selon le préfixe
#    ${element_type}=    Set Variable    input
#    ${locator_key}=    Set Variable    ${EachItem}

#    # Vérifier les préfixes
#    IF    $EachItem.startswith('select_')
#    ${element_type}=    Set Variable    select
#    ${locator_key}=    Set Variable    ${EachItem.replace('select_', '', 1)}
#    ELSE IF    $EachItem.startswith('radio_')
#    ${element_type}=    Set Variable    radio
#    ${locator_key}=    Set Variable    ${EachItem.replace('radio_', '', 1)}
#    ELSE IF    $EachItem.startswith('check_')
#    ${element_type}=    Set Variable    checkbox
#    ${locator_key}=    Set Variable    ${EachItem.replace('check_', '', 1)}
#    END

#    # Log pour le type d'élément
#    Log    Type d'élément: ${element_type} pour la clé: ${EachItem}
#    Log Dictionary    ${ListInput}
#    # Log pour le locator clé
#    Log    Locator clé: ${locator_key} pour la clé: ${EachItem}

#    # Obtenir l'élément avec la clé appropriée (sans préfixe)
#    ${Nb}=    Browser.Get Element Count    ${Locator}[${locator_key}]
#    IF    ${Nb} > 1
#    ${elements}=    Browser.Get Elements    ${Locator}[${locator_key}]
#    ${elem}=    Get From List    ${elements}    ${Ind}
#    ${Ind}=    Evaluate    ${Ind} + 1
#    ELSE
#    ${elem}=    Set Variable    ${Locator}[${locator_key}]
#    ${Ind}=    Set Variable    0
#    END

#    # Effectuer l'action selon le type d'élément
#    IF    '${element_type}' == 'input'
#    Type Text    ${elem}    ${Value}
#    IF    '${PressKey}' != 'None'
#    Press Keys    ${elem}    ${PressKey}
#    END
#    ELSE IF    '${element_type}' == 'select'
#    Select Options By    ${elem}    value    ${Value}
#    ELSE IF    '${element_type}' == 'radio'
#    IF    '${Value}' == 'true' or '${Value}' == 'True'
#    Click    ${elem}
#    END
#    ELSE IF    '${element_type}' == 'checkbox'
#    ${is_checked}=    Get Property    ${elem}    checked
#    IF    ('${Value}' == 'true' or '${Value}' == 'True') != ${is_checked}
#    Click    ${elem}
#    END
#    END
#    END
#    END

InputTypeSmartText
    [Documentation]    Saisir différents types de champs en identifiant le type avec un préfixe dans la clé :
    ...    - Utiliser préfixe "select_" pour les listes déroulantes
    ...    - Utiliser préfixe "radio_" pour les boutons radio
    ...    - Utiliser préfixe "check_" pour les cases à cocher
    ...    - Sans préfixe, champ texte par défaut
    ...    - {PressKey} : Ajoute un Press Key si valeur differente de None
    ...    - {Locator} : Liste des locators des champs à parcourir
    ...    - {ListInput} : Valeurs à saisir/sélectionner pour chaque champ
    [Arguments]    ${PressKey}    ${Locator}    ${ListInput}

    @{ListKey}    Get Dictionary Keys    ${ListInput}    sort_keys=False
    ${Ind}    Set Variable    0
    ${Current_Key}    Set Variable    ${EMPTY}

    FOR    ${EachItem}    IN    @{ListKey}
        IF    '${Current_Key}' != '${EachItem}'
            ${Ind}    Set Variable    0
            ${Current_Key}    Set Variable    ${EachItem}
        END

        ${Value}    Get From Dictionary    ${ListInput}    ${EachItem}
        Log    ${EachItem} , ${Value}

        IF    "${Value}" != "''"
            # Déterminer le type d'élément selon le préfixe
            ${element_type}    Set Variable    input
            ${locator_key}    Set Variable    ${EachItem}

            # Vérifier les préfixes et déterminer le type d'élément
            IF    $EachItem.startswith('select_')
                ${element_type}    Set Variable    select
            ELSE IF    $EachItem.startswith('radio_')
                ${element_type}    Set Variable    radio
            ELSE IF    $EachItem.startswith('check_')
                ${element_type}    Set Variable    checkbox
            END

            # Log pour debug
            Log    Type d'élément: ${element_type} pour la clé: ${EachItem}
            Log    Recherche du locator avec la clé: ${locator_key}

            # Vérifier si la clé existe dans le dictionnaire des locators
            ${key_exists}    Run Keyword And Return Status
            ...    Dictionary Should Contain Key    ${Locator}    ${locator_key}

            IF    not ${key_exists}
                Log    WARN    Clé '${locator_key}' non trouvée dans les locators
                CONTINUE
            END

            # Obtenir l'élément avec la clé appropriée
            ${Nb}    Browser.Get Element Count    ${Locator}[${locator_key}]
            IF    ${Nb} > 1
                ${elements}    Browser.Get Elements    ${Locator}[${locator_key}]
                ${elem}    Get From List    ${elements}    ${Ind}
                ${Ind}    Evaluate    ${Ind} + 1
            ELSE
                ${elem}    Set Variable    ${Locator}[${locator_key}]
                ${Ind}    Set Variable    0
            END

            # Effectuer l'action selon le type d'élément
            IF    '${element_type}' == 'input'
                Type Text    ${elem}    ${Value}
                IF    '${PressKey}' != 'None'
                    Press Keys    ${elem}    ${PressKey}
                END
            ELSE IF    '${element_type}' == 'select'
                Select Options By    ${elem}    value    ${Value}
            ELSE IF    '${element_type}' == 'radio'
                IF    '${Value}' == 'true' or '${Value}' == 'True'
                    Click    ${elem}
                END
            ELSE IF    '${element_type}' == 'checkbox'
                ${is_checked}    Get Property    ${elem}    checked
                IF    ('${Value}' == 'true' or '${Value}' == 'True') != ${is_checked}
                    Click    ${elem}
                END
            END
        END
    END

Verification Text By TextValue
    [Documentation]    - Permet de verifier les editos \ affichées dans la page
    ...    - Donnees en entrée : Liste des libelles (dic), Liste des locators
    [Arguments]    ${List}    ${List_Locators}    # Les data(s) presentes dans la page a verifier
    Comment    On recupere tous les ID du dictionnaire
    @{ListKey}    Get Dictionary Keys    ${List}    sort_keys=False
    Comment    initialiser l index pour les elements en doublons, ils doivent se suivrent dans la liste
    ${Ind}    Set Variable    0
    ${Current_Key}    Set Variable    ${EMPTY}
    Comment    Boucle sur toutes les ID
    FOR    ${EachItem}    IN    @{ListKey}
        IF    '${Current_Key}' != '${EachItem}'
            Comment    Remettre a zero l index la sequence des doublons dans la liste est rompue
            ${Ind}    Set Variable    0
            ${Current_Key}    Set Variable    ${EachItem}
        END
        Comment    Lire la valeur de la cléf
        ${Value}    Get From Dictionary    ${List}    ${EachItem}
        Log    ${EachItem} , ${Value}
        Comment    Si la valeur est non vide, alors vérifier le texte dans le champ
        IF    '${Value}' \ != "''" or "${Value}" != '${EMPTY}'
            Comment    Vérifier \ la valeur non vide dans le champ équivalent    id=${EachItem} >> text=${Value}
            Comment    Pour les elements multiples, selectionner l element en focntion de sa place dans la liste
            ${Nb}    Browser.Get Element Count    ${List_Locators}[${EachItem}]'${Value}'
            IF    ${Nb} > 1
                Comment    ${ind}    Fetch From Right    ${List_Locators}[${EachItem}]'${Value}'    nth=
                Comment    ${ind}    Set Variable If    ${ind} > 0    ${ind}    0
                ${elements}    Browser.Get Elements    ${List_Locators}[${EachItem}]'${Value}'
                ${elem}    Get From List    ${elements}    ${Ind}
                ${Ind}    Evaluate    ${Ind} + 1
            ELSE
                ${elem}    Set Variable    ${List_Locators}[${EachItem}]'${Value}'
                Comment    Remettre a zero l index la sequence des doublons dans la liste est rompue
                ${Ind}    Set Variable    0
            END
            ${Result}    Get Text    ${elem}
            ${Len}    Get Length    ${Value}
            Comment    ${Len}    Evaluate    ${Len} + 1
            ${Str}    Get Substring    ${Result}    0    ${Len}
            ${Ret}    Run Keyword And Continue On Failure    Should Be Equal As Strings    ${Str}    ${Value}
            Log Many    Compare Result=${Ret}    Locator=${elem}    Expected=${Value}    Actual=${Result} , ${Str}
        END
    END

Verification Libelles
    [Documentation]    - Permet de verifier les editos \ affichées dans la page
    ...    - Donnees en entrée : Liste des libelles (dic), Liste des locators
    [Arguments]    ${List}    ${List_Locators}    # Les data(s) presentes dans la page a verifier
    Comment    On recupere tous les ID du dictionnaire
    @{ListKey}    Get Dictionary Keys    ${List}
    Comment    Boucle sur toutes les ID
    FOR    ${EachItem}    IN    @{ListKey}
        Comment    Lire la valeur de la cléf
        ${Value}    Get From Dictionary    ${List}    ${EachItem}
        Log    ${EachItem} , ${Value}
        Comment    Si la valeur est non vide, alors vérifier le texte dans le champ
        IF    "${Value}" != "''" or "${Value}" != '${EMPTY}'
            Comment    Vérifier \ la valeur non vide dans le champ équivalent    id=${EachItem} >> text=${Value}
            ${Result}    Run Keyword And Continue On Failure
            ...    Get Text
            ...    ${List_Locators}[${EachItem}]
            ...    ==
            ...    ${Value}
            Log Many    Locator=${EachItem}    Expected=${Value}    Actual=${Result}
        END
    END

Verification ContainsText
    [Documentation]    - Permet de verifier les editos \ affichées dans la page
    ...    - Donnees en entrée : Liste des libelles (dic), Liste des locators
    [Arguments]    ${List}    ${List_Locators}    # Les data(s) presentes dans la page a verifier
    Comment    On recupere tous les ID du dictionnaire
    @{ListKey}    Get Dictionary Keys    ${List}
    Comment    Boucle sur toutes les ID
    FOR    ${EachItem}    IN    @{ListKey}
        Comment    Lire la valeur de la cléf
        ${Value}    Get From Dictionary    ${List}    ${EachItem}
        Log    ${EachItem} , ${Value}
        ${Str}    Get Substring    ${Value}    0
        ${locator}    Replace String    ${List_Locators}[${EachItem}]    999    ${Str}    count=1
        Comment    Si la valeur est non vide, alors vérifier le texte dans le champ
        IF    "${Value}" != "''" or "${Value}" != '${EMPTY}'
            Comment    Vérifier \ la valeur non vide dans le champ équivalent    id=${EachItem} >> text=${Value}
            ${Result}    Get Text    ${locator}
            ${Ret}    Run Keyword And Continue On Failure    Should Contain    ${Result}    ${Value}
            Log Many
            ...    Compare Result=${Ret}
            ...    Locator=${locator} , ${EachItem}
            ...    Expected=${Value}
            ...    Actual=${Result}
        END
    END

# ReturnID
#    [Arguments]    ${Element_Path}    ${index}=0    # Par défaut on prend le premier espace
#    [Documentation]    Récupère dynamiquement l'ID du bouton d'espace enfant
#    Comment    button.btn.btn-sm.btn-secondary.d-flex:has(span:text("Voir le profil"))
#    ${locator}    Set Variable    ${Element_Path}
#    ${Nb}    Browser.Get Element Count    ${locator}
#    IF    ${Nb} > 1
#    ${elements}    Browser.Get Elements    ${locator}
#    ${element_id}    Set variable    ${elements}[${index}]
#    ELSE
#    ${element_id}    Set Variable    ${locator}
#    END
#    ${element}    Browser.Get Element    ${element_id}
#    ${element_id}    Get Attribute    ${element}    id
#    RETURN    id=${element_id}

ReturnID
    [Documentation]    Récupère dynamiquement l'ID d'un enfant pour accéder à son espace ou voir son profil
    ...    ${Element_Path} : Sélecteur des éléments (gardé pour compatibilité)
    ...    ${index} : Index de l'élément (méthode originale)
    ...    ${nom_enfant} : Nom de l'enfant pour recherche par nom (nouvelle méthode - peut être partiel)
    [Arguments]    ${Element_Path}    ${index}=0    ${nom_enfant}=${EMPTY}

    IF    "${nom_enfant}" != "${EMPTY}"
        # D'abord, vérifier si on est sur la page liste des enfants ou dans l'espace enfant
        ${child_cards_count}    Browser.Get Element Count    xpath=//div[@class='title-style-card']

        IF    ${child_cards_count} > 0
            # On est sur la page liste des enfants - recherche classique
            ${card_locator}    Set Variable
            ...    xpath=//div[@class='title-style-card'][contains(text(), '${nom_enfant}')]/ancestor::div[contains(@class, 'card')]

            # Vérifier que l'enfant existe
            ${element_count}    Browser.Get Element Count    ${card_locator}
            IF    ${element_count} == 0
                # Essayer une recherche normalisée
                ${nom_normalise}    Strip String    ${nom_enfant}
                ${card_locator_norm}    Set Variable
                ...    xpath=//div[@class='title-style-card'][contains(normalize-space(text()), '${nom_normalise}')]/ancestor::div[contains(@class, 'card')]
                ${element_count}    Browser.Get Element Count    ${card_locator_norm}

                IF    ${element_count} == 0
                    # Logs pour debug
                    Log    Recherche échouée pour: '${nom_enfant}'
                    ${all_names}    Browser.Get Elements    xpath=//div[@class='title-style-card']
                    FOR    ${name_elem}    IN    @{all_names}
                        ${name_text}    Get Text    ${name_elem}
                        Log    Nom trouvé dans la page: '${name_text}'
                    END
                    Fail
                    ...    Aucun enfant trouvé avec le nom: '${nom_enfant}'. Vérifiez les noms disponibles dans les logs ci-dessus.
                ELSE
                    ${card_locator}    Set Variable    ${card_locator_norm}
                END
            ELSE IF    ${element_count} > 1
                Log    Plusieurs enfants trouvés avec le nom: '${nom_enfant}', utilisation du premier    WARN
            END

            # Chercher le bouton dans cette carte
            ${button_locator}    Set Variable    ${card_locator}//button[contains(@id, 'access-space-')]
            ${button_element}    Browser.Get Element    ${button_locator}
            ${element_id}    Get Attribute    ${button_element}    id

            Log    ID bouton trouvé pour '${nom_enfant}': ${element_id}
            RETURN    id=${element_id}
        ELSE
            # On est dans l'espace enfant - chercher par le nom affiché dans le header
            ${name_in_header}    Browser.Get Element Count
            ...    xpath=//div[contains(@id, 'userFirstName') and contains(text(), '${nom_enfant}')]
            IF    ${name_in_header} > 0
                # Chercher le bouton "Voir le profil" dans cette page
                ${profile_button}    Browser.Get Element Count    button[id*="access-space-"]
                IF    ${profile_button} > 0
                    ${button_element}    Browser.Get Element    button[id*="access-space-"]
                    ${element_id}    Get Attribute    ${button_element}    id
                    Log    ID bouton "Voir le profil" trouvé dans l'espace enfant: ${element_id}
                    RETURN    id=${element_id}
                ELSE
                    Fail    Bouton "Voir le profil" non trouvé dans l'espace enfant
                END
            ELSE
                Log    Nom '${nom_enfant}' non trouvé dans l'espace enfant actuel
                # Fallback : utiliser la méthode par index
                ${locator}    Set Variable    ${Element_Path}
                ${Nb}    Browser.Get Element Count    ${locator}
                IF    ${Nb} > 1
                    ${elements}    Browser.Get Elements    ${locator}
                    ${element_id}    Set Variable    ${elements}[${index}]
                ELSE
                    ${element_id}    Set Variable    ${locator}
                END
                ${element}    Browser.Get Element    ${element_id}
                ${element_id}    Get Attribute    ${element}    id
                RETURN    id=${element_id}
            END
        END
    ELSE
        # Méthode originale par index (exactement comme votre version qui fonctionne)
        ${locator}    Set Variable    ${Element_Path}
        ${Nb}    Browser.Get Element Count    ${locator}
        IF    ${Nb} > 1
            ${elements}    Browser.Get Elements    ${locator}
            ${element_id}    Set Variable    ${elements}[${index}]
        ELSE
            ${element_id}    Set Variable    ${locator}
        END
        ${element}    Browser.Get Element    ${element_id}
        ${element_id}    Get Attribute    ${element}    id
        RETURN    id=${element_id}
    END
DeleteAllItemsByCategory
    [Documentation]    Supprime tous les éléments d'une catégorie spécifique en cliquant sur les croix
    ...    ${category_name} peut être : Music, Serie, Book, Hobby, Food, DislikedFood
    ...    Par exemple : DeleteAllItemsByCategory    Music
    [Arguments]    ${category_name}

    # Définir le pattern d'ID en fonction de la catégorie
    ${id_pattern}    Set Variable If
    ...    '${category_name}' == 'Music'    favoriteMusic-
    ...    '${category_name}' == 'Serie'    favoriteSerie-
    ...    '${category_name}' == 'Book'    favoriteBook-
    ...    '${category_name}' == 'Hobby'    favoriteHobby-
    ...    '${category_name}' == 'Food'    likedFood-
    ...    '${category_name}' == 'DislikedFood'    dislikedFood-
    ...    favorite${category_name}-

    # Vérifier s'il y a des éléments à supprimer
    ${locator}    Set Variable    [id^="${id_pattern}"]
    ${count}    Browser.Get Element Count    ${locator}

    # Tant qu'il y a des éléments à supprimer
    WHILE    ${count} > 0
        # Cibler spécifiquement le premier élément avec nth=0
        Click    ${locator} >> nth=0
        # Attendre un peu pour éviter les conditions de course
        Sleep    0.1s

        # Vérifier combien d'éléments restent
        ${count}    Browser.Get Element Count    ${locator}
    END

    Log    Tous les éléments de type ${category_name} ont été supprimés

DeleteMultipleCategories
    [Documentation]    Supprime tous les éléments pour plusieurs catégories en une seule opération
    ...    ${categories_list} est une liste de catégories à supprimer (ex: Music,Serie,Book,Hobby)
    [Arguments]    ${categories_list}

    @{categories}    Split String    ${categories_list}    ,

    FOR    ${category}    IN    @{categories}
        DeleteAllItemsByCategory    ${category}
    END

ClearTextInputsByCategory
    [Documentation]    Vide la valeur des champs texte simples (sans tags/croix)
    ...    ${category_name} peut être : Color, Animal, etc.
    ...    Par exemple : ClearTextInputsByCategory    Color
    [Arguments]    ${category_name}

    # Définir l'ID du champ en fonction de la catégorie
    ${input_id}    Set Variable If
    ...    '${category_name}' == 'Color'    couleur
    ...    '${category_name}' == 'Animal'    animal
    ...    ${category_name}    # valeur par défaut

    # Vérifier si le champ existe
    ${exists}    Browser.Get Element Count    id=${input_id}

    IF    ${exists} > 0
        # Effacer le contenu du champ
        Fill Text    id=${input_id}    ${EMPTY}
        Log    Champ texte ${category_name} vidé
    ELSE
        Log    Le champ texte ${category_name} n'a pas été trouvé
    END

CleanCenterOfInterestTab
    [Documentation]    Nettoie un onglet complet des centres d'intérêt
    ...    ${tab_id} est l'ID du bouton d'onglet à cliquer
    ...    ${tag_categories} est une liste de catégories avec tags à supprimer, séparées par des virgules
    ...    ${text_categories} est une liste de catégories avec champs texte à vider, séparées par des virgules
    [Arguments]    ${tab_id}    ${tag_categories}=${EMPTY}    ${text_categories}=${EMPTY}
    Click    id=${tab_id}
    IF    '${tag_categories}' != '${EMPTY}'
        DeleteMultipleCategories    ${tag_categories}
    END
    IF    '${text_categories}' != '${EMPTY}'
        @{text_cats}    Split String    ${text_categories}    ,
        FOR    ${category}    IN    @{text_cats}
            ClearTextInputsByCategory    ${category}
        END
    END

Element Should Not Exist
    [Arguments]    ${selector}    ${message}=${None}
    ${count}    Browser.Get Element Count    ${selector}
    IF    ${count} != 0
        Fail    ${message or "L'élément '${selector}' existe alors qu'il ne devrait pas être présent"}
    END

Recherche Et Suppression D'un Elément
    [Documentation]    Search for an element by name, delete it, and optionally save changes
    [Arguments]    ${name_input}    ${element_locator_template}    ${delete_button}    ${save_button}=${NONE}
    ${MAX_LENGTH}    Set Variable    20
    ${search_text}    Get Substring    ${name_input}    0    ${MAX_LENGTH}
    ${element_locator}    Replace String    ${element_locator_template}    999    ${search_text}    count=1
    Click    ${element_locator}
    Click    ${delete_button}

    # Enregistrer si un bouton d'enregistrement est fourni
    IF    '${save_button}' != '${NONE}' and '${save_button}' != '${EMPTY}'
        Click    ${save_button}
    END

Recherche Et Suppression D'un Membre De Famille
    [Documentation]    Search for a family member by first and last name and delete it
    [Arguments]
    ...    ${first_name}
    ...    ${last_name}
    ...    ${element_locator_template}
    ...    ${delete_button}
    ...    ${save_button}=${NONE}
    ${MAX_LENGTH}    Set Variable    20
    ${full_name}    Catenate    SEPARATOR=    ${first_name}    ${SPACE}    ${last_name}
    ${search_text}    Get Substring    ${full_name}    0    ${MAX_LENGTH}
    ${element_locator}    Replace String    ${element_locator_template}    999    ${search_text}    count=1
    Click    ${element_locator}
    Click    ${delete_button}
    IF    '${save_button}' != '${NONE}' and '${save_button}' != '${EMPTY}'
        Click    ${save_button}
    END

Naviguer Vers Section Et Gerer Popup
    [Documentation]    Navigate to a section and handle the popup
    [Arguments]    ${section_locator}    ${popup_keyword}    @{popup_args}
    Click    ${section_locator}
    Run Keyword    ${popup_keyword}    @{popup_args}

Gérer Section Et Popup
    [Arguments]    ${popup_modifier}    ${popup_enregistrer}    @{actions}
    Click    ${popup_modifier}
    FOR    ${action}    IN    @{actions}
        Run Keyword    ${action}
    END
    Click    ${popup_enregistrer}

ClearAllInputs
    [Documentation]    Vide tous les champs de saisie sur la page
    # Étape 1: Récupérer tous les inputs possibles
    ${inputs}    Browser.Get Elements    input:visible,textarea:visible
    ${count}    Get Length    ${inputs}
    Log    Trouvé ${count} champs à vider

    # Étape 2: Remplacer tout le texte par vide
    FOR    ${input}    IN    @{inputs}
        Fill Text    ${input}    ${EMPTY}
    END
    Log    ${count} champs ont été vidés

ClearSectionPopup
    [Documentation]    Ouvre la popup de modification d'une section et vide tous les champs
    ...    Laisse la popup ouverte pour permettre l'enregistrement ou l'annulation
    [Arguments]    ${modifier_button_id}    ${popup_selector}=.modal-content

    # Étape 1: Attendre et cliquer sur le bouton modifier
    Wait For Elements State    ${modifier_button_id}    visible    timeout=5s
    Click    ${modifier_button_id}

    # Étape 2: Attendre que la popup soit visible
    Wait For Elements State    ${popup_selector}    visible    timeout=5s

    # Étape 3: Trouver tous les champs de saisie dans la popup et les vider
    ${inputs}    Browser.Get Elements    ${popup_selector} >> input:visible,textarea:visible
    ${count}    Get Length    ${inputs}
    Log    Trouvé ${count} champs à vider dans la popup

    FOR    ${input}    IN    @{inputs}
        Fill Text    ${input}    ${EMPTY}
    END

    Log    ${count} champs ont été vidés dans la popup
