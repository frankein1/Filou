*** Settings ***
Documentation       Keywords transverses :
...                 - Gestion des écrans IHM

Library             Collections
Library             OperatingSystem
Resource            ../resources/common/Keywords.resource


*** Keywords ***
Navigate To Habitudes De Vie
    [Documentation]    Navigate to the Habitudes de Vie page
    Wait For Elements State    ${habitudes}[elements][habitudes]    Enabled
    Click    ${habitudes}[elements][habitudes]

Verify Habitudes De Vie Page
    [Documentation]    Verify text elements on the Habitudes de Vie page
    [Arguments]    ${List_Textes}
    Verification Libelles    ${List_Textes}    ${habitudes}[elements]

Modify Caractere Enfant Section
    [Documentation]    Modify the Caractère de l'enfant section
    [Arguments]    ${texte_caractere}
    Wait For Elements State    ${popup_caractere_enfant}[elements][modifier]    Enabled
    Modifier Section Caractere    ${texte_caractere}    ${popup_caractere_enfant}[elements]
    ...    id=${popup_caractere_enfant}[elements][modifier]
    ...    id_save=${popup_caractere_enfant}[elements][enregistrer]

Modify Sommeil Section
    [Documentation]    Modify the Sommeil section
    [Arguments]    ${texte_sommeil}
    Wait For Elements State    ${popup_sommeil}[elements][modifier]    Enabled
    Modifier Section Caractere    ${texte_sommeil}    ${popup_sommeil}[elements]
    ...    id=${popup_sommeil}[elements][modifier]
    ...    id_save=${popup_sommeil}[elements][enregistrer]

Modify Hygiene Section
    [Documentation]    Modify the Hygiène section
    [Arguments]    ${texte_hygiene}
    Wait For Elements State    ${popup_hygiene}[elements][modifier]    Enabled
    Modifier Section Caractere    ${texte_hygiene}    ${popup_hygiene}[elements]
    ...    id=${popup_hygiene}[elements][modifier]
    ...    id_save=${popup_hygiene}[elements][enregistrer]

Modify Repas Section
    [Documentation]    Modify the Repas section
    [Arguments]    ${texte_repas}
    Wait For Elements State    ${popup_repas}[elements][modifier]    Enabled
    Modifier Section Caractere    ${texte_repas}    ${popup_repas}[elements]
    ...    id=${popup_repas}[elements][modifier]
    ...    id_save=${popup_repas}[elements][enregistrer]

Modifier Section Caractere
    [Documentation]    Modifie la section Caractère de l'enfant
    [Arguments]      ${texte_caractere}    ${locator}    ${id}    ${id_save}    ${modifier}=True
    Wait For Elements State    ${id}    visible    timeout=5s
    Click    ${id}
    # Utiliser les valeurs fournies ou par défaut
    InputTypeSmartText   None    ${locator}    ${texte_caractere}
    Click    ${id_save}
    Wait For Elements State    ${id}    visible    timeout=5s

Page Habitudes De Vie
    [Documentation]    Manage the Habitudes de Vie page based on user profile
    ...    - ${profil}: User profile (Referent, Family, Family_Assistant, Educator, Officer)
    ...    - ${sections_to_modify}: Dictionary with sections to modify and their texts
    ...    - ${List_Textes}: Text elements to verify on the page
    [Arguments]    ${profil}    ${sections_to_modify}    ${List_Textes}

    ${allowed_profiles}    Create List    Referent    Family    Family_Assistant    Educator    Officer
    ${is_allowed}    Evaluate    $profil in $allowed_profiles

    IF    ${is_allowed}
        Navigate To Habitudes De Vie
        Verify Habitudes De Vie Page    ${List_Textes}
        # Check which sections to modify based on the dictionary
        ${caractere_text}    Get From Dictionary    ${sections_to_modify}    caractere    ${EMPTY}
        ${sommeil_text}    Get From Dictionary    ${sections_to_modify}    sommeil    ${EMPTY}
        ${hygiene_text}    Get From Dictionary    ${sections_to_modify}    hygiene    ${EMPTY}
        ${repas_text}    Get From Dictionary    ${sections_to_modify}    repas    ${EMPTY}
        IF    "'$caractere_text' != '${EMPTY}'' != '$EMPTY'"
            Modify Caractere Enfant Section    ${caractere_text}
        END
        IF    "'$sommeil_text' != '${EMPTY}'' != '$EMPTY'"
            Modify Sommeil Section    ${sommeil_text}
        END
        IF    "'$hygiene_text' != '${EMPTY}'' != '$EMPTY'"
            Modify Hygiene Section    ${hygiene_text}
        END
        IF    "'$repas_text' != '${EMPTY}'' != '$EMPTY'"    Modify Repas Section    ${repas_text}
    ELSE
        Log    Profile ${profil} does not have access to Habitudes De Vie    level=WARN
    END

Verification Et Remplissage Libelles
    [Arguments]    ${Dict_Values}    ${Dict_Label_Locators}    ${Dict_Input_Locators}    ${PressKey}=None
    [Documentation]    Vérifie la présence des libellés ET remplit les champs associés en dessous :
    ...    - ${Dict_Values} : Dictionnaire avec les clés à vérifier/remplir et leurs valeurs
    ...    - ${Dict_Label_Locators} : Dictionnaire des locators pour vérifier les libellés
    ...    - ${Dict_Input_Locators} : Dictionnaire des locators pour les champs à remplir
    ...    - ${PressKey} : Touche optionnelle à appuyer après la saisie (None par défaut)
    Comment    Récupérer les clés du dictionnaire
    @{ListKey}    Get Dictionary Keys    ${Dict_Values}    sort_keys=False
    Comment    Initialiser l'index pour les éléments en doublons
    ${Ind}    Set Variable    0
    ${Current_Key}    Set Variable    ${EMPTY}
    
    FOR    ${EachItem}    IN    @{ListKey}
        IF    '${Current_Key}' != '${EachItem}'
            Comment    Remettre à zéro l'index - la séquence des doublons est rompue
            ${Ind}    Set Variable    0
            ${Current_Key}    Set Variable    ${EachItem}
        END
        
        Comment    Lire la valeur de la clé
        ${Value}    Get From Dictionary    ${Dict_Values}    ${EachItem}
        Log    ${EachItem} , ${Value}
        
        Comment    1. Vérifier le libellé si un locator est fourni
        ${label_exists}    Run Keyword And Return Status    Dictionary Should Contain Key    ${Dict_Label_Locators}    ${EachItem}
        IF    ${label_exists}
            ${label_locator}    Get From Dictionary    ${Dict_Label_Locators}    ${EachItem}
            ${label_text}    Get Text    ${label_locator}
            Log    Vérification du libellé: ${EachItem} - Attendu: ${EachItem}, Trouvé: ${label_text}
            Run Keyword And Continue On Failure    Should Contain    ${label_text}    ${EachItem}
            ...    Le libellé ${EachItem} n'est pas présent ou est incorrect
        END
        
        Comment    2. Remplir le champ si la valeur n'est pas vide
        IF    "${Value}" != "''" and "${Value}" != "${EMPTY}"
            Comment    Récupérer le locator du champ à remplir
            ${input_locator}    Get From Dictionary    ${Dict_Input_Locators}    ${EachItem}
            
            Comment    Gestion des éléments multiples
            ${Nb}    Browser.Get Element Count    ${input_locator}
            IF    ${Nb} > 1
                ${elements}    Browser.Get Elements    ${input_locator}
                ${elem}    Get From List    ${elements}    ${Ind}
                ${Ind}    Evaluate    ${Ind} + 1
            ELSE
                ${elem}    Set Variable    ${input_locator}
                Comment    Remettre à zéro l'index
                ${Ind}    Set Variable    0
            END
            
            Comment    Saisir la valeur dans le champ
            Type Text    ${elem}    ${Value}
            IF    '${PressKey}' != 'None'    Press Keys    ${elem}    ${PressKey}
        END
    END