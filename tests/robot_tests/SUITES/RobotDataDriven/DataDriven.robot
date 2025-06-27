# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation       Automatisation du questionnaire "Vie Quotidienne" avec approche data-driven

Library             Browser
Library             DataDriver    questionnaire_data.xlsx    sheet_name=Data
Resource            ../../KEYWORD/ase_pages.robot
Resource            ../../DATA/DataAutonomie.robot
Resource            ../../KEYWORD/KeywordAccueil.resource

Suite Setup         Initialiser le questionnaire    ${a_ENV}    ${HEADLESS}
Suite Teardown      Finaliser et fermer
Test Template       Répondre à la question


*** Variables ***
${a_ENV}                            Dev    # Dev / Rcti
${PROXY}                            False    # True / False
${BROWSER}                          chromium    # chromium / ie
${TIMEOUT}                          10s    # Augmenté pour plus de fiabilité
${PREV_QUESTION_ID}                 None    # Initialiser la variable
${CURRENT_QUESTION_PROCESSED}       False    # Pour savoir si on a déjà traité la question courante
${NEXT_QUESTION_ID}                 None    # Pour détecter quand la question va changer
@{SELECTED_ANSWERS}                 @{EMPTY}


*** Test Cases ***
Répondre au questionnaire en utilisant    [Tags]    questionnaire
    ${idQuestion}    ${question_text}    ${question_type}    ${idAnswer}    ${answer}    ${is_correct}    ${subquestion}


*** Keywords ***
Répondre à la question
    [Arguments]
    ...    ${idQuestion}
    ...    ${question_text}
    ...    ${question_type}
    ...    ${idAnswer}
    ...    ${answer}
    ...    ${is_correct}
    ...    ${subquestion}

    # DÉBOGAGE - Afficher l'état actuel
    Log
    ...    Question: ${idQuestion}, Réponse: ${idAnswer} (${answer}), Correcte: ${is_correct}, Sous-question: ${subquestion}
    ...    DEBUG
    Log    Réponses sélectionnées: ${SELECTED_ANSWERS}    DEBUG

    # Vérifier si on passe à une nouvelle question
    ${question_changed}=    Run Keyword And Return Status
    ...    Should Not Be Equal As Strings
    ...    ${idQuestion}
    ...    ${PREV_QUESTION_ID}

    # Déterminer si cette ligne est une sous-question
    ${is_subquestion}=    Run Keyword And Return Status
    ...    Should Not Be Equal As Strings    ${subquestion}    ${EMPTY}

    # Important: Vérifier si la sous-question est liée à une réponse sélectionnée précédemment
    ${process_subquestion}=    Set Variable    ${TRUE}
    IF    ${is_subquestion}
        ${parent_selected}=    Run Keyword And Return Status
        ...    List Should Contain Value    ${SELECTED_ANSWERS}    ${subquestion}
        # Si ce n'est pas une sous-question liée à une réponse sélectionnée, on l'ignore
        IF    not ${parent_selected}
            Log    Ignorant la sous-question car sa réponse parente n'a pas été sélectionnée    DEBUG
            Set Variable    ${process_subquestion}    ${FALSE}
            RETURN
        END
    END

    # Si on change de question principale (pas une sous-question)
    IF    ${question_changed} and not ${is_subquestion}
        Passer à Nouvelle Question    ${idQuestion}
    ELSE IF    ${question_changed} and ${is_subquestion} and ${process_subquestion}
        # Pour une sous-question, on ne clique pas sur suivant mais on attend qu'elle s'affiche
        Log    Attente de l'affichage de la sous-question ${idQuestion}    DEBUG

        # Utiliser un sélecteur plus spécifique pour la sous-question
        # Construire un sélecteur qui cherche le texte contenant à la fois le numéro et une partie du texte de la question
        ${partial_text}=    Get Substring    ${question_text}    0    40
        ${selector}=    Set Variable    xpath=//div[@id='question-title'][contains(text(), '${partial_text}')]

        Wait For Elements State
        ...    ${selector}
        ...    visible
        ...    timeout=${TIMEOUT}

        Set Suite Variable    ${PREV_QUESTION_ID}    ${idQuestion}
        Take Screenshot
    END

    # Sélectionner la réponse seulement si elle est marquée comme correcte
    IF    '${is_correct}' == 'TRUE'
        ${success}=    Sélectionner Réponse    ${answer}    ${idAnswer}
        IF    ${success}
            Log    Réponse ${idAnswer} ajoutée à SELECTED_ANSWERS    DEBUG
        END
    END

Passer à Nouvelle Question
    [Arguments]    ${idQuestion}
    # Si ce n'est pas la première question, cliquer sur "Suivant"
    IF    '${PREV_QUESTION_ID}' != 'None'
        Sleep    1s
        Click    id=button-next
        Sleep    2s
    END

    # Attendre que la nouvelle question soit visible
    ${question_visible}=    Run Keyword And Return Status    Wait For Elements State
    ...    id=question-title
    ...    visible
    ...    timeout=${TIMEOUT}

    # Si le premier sélecteur ne fonctionne pas, essayer un autre
    IF    not ${question_visible}
        Wait For Elements State
        ...    xpath=//div[contains(@class, "question-title")]
        ...    visible
        ...    timeout=${TIMEOUT}
    END

    # Mémoriser l'ID de la question actuelle
    Set Suite Variable    ${PREV_QUESTION_ID}    ${idQuestion}
    Take Screenshot

Sélectionner Réponse
    [Arguments]    ${answer}    ${idAnswer}

    # Essayer plusieurs sélecteurs pour trouver la réponse
    ${clicked}=    Run Keyword And Return Status    Click
    ...    xpath=//label[contains(text(), "${answer}")]

    # Si le premier n'a pas fonctionné, essayer le deuxième
    IF    not ${clicked}
        ${clicked}=    Run Keyword And Return Status    Click
        ...    xpath=//span[contains(text(), "${answer}")]
    END

    # Si le deuxième n'a pas fonctionné, essayer le troisième
    IF    not ${clicked}
        ${clicked}=    Run Keyword And Return Status    Click
        ...    xpath=//*[contains(text(), "${answer}")]
    END

    # Si un clic a réussi, mémoriser la réponse
    IF    ${clicked}
        Log    Réponse ${idAnswer} sélectionnée avec succès    INFO
        Append To List    ${SELECTED_ANSWERS}    ${idAnswer}
        Log    Réponses actuelles: ${SELECTED_ANSWERS}    DEBUG
        RETURN    ${TRUE}
    ELSE
        Log    Impossible de cliquer sur la réponse: ${answer}    WARN
        RETURN    ${FALSE}
    END
    RETURN    ${FALSE}

Initialiser le questionnaire
    [Arguments]    ${a_ENV}    ${HEADLESS}
    IHM Suite SetUp    ${a_ENV}    ${HEADLESS}
    Comment    Page de connexion / profil Enfant
    KC Login    ${KC_profil_referent_2}
    # ${locator}=    ReturnID    ${page_accueil}[elements][button_espace]    2
    # Click    ${locator}
    Wait For Elements State    id=menu-autonomy-text    visible    2s
    Click    id=menu-autonomy-text
    Wait For Page To Be Loaded
    Sleep    2s
    Wait For Elements State    id=send-form    enabled    2s
    Sleep    2s
    Click    id=send-form
    Wait For Page To Be Loaded
    Wait For Elements State    id=searchEventInvitation    visible
    Click    id=searchEventInvitation
    Type Text    id=searchEventInvitation    Sophie
    Click    (//li[normalize-space()='Sophie Lefevre_06'])[1]
    Select Options By    id=purposeId    value    Entretien des 16 ans
    Click    " Mon projet d’insertion professionnelle "
    Click    id=btnSave
    Deconnecter
    # Initialiser le questionnaire
    KC Login    ${jeune}
    Wait For Elements State    id=menu-autonomy-text    visible    10s
    Click    id=menu-autonomy-text
    Click    //a[@id='form-status-0']//div[contains(text(),'Commencer')]
    Click    //a[@id='submit-continue']
    Click    (//h3[contains(text(),'Mon projet d’insertion professionnelle')])[1]

    # Initialiser les variables de suivi avec une liste vide
    ${empty_list}=    Create List
    Set Suite Variable    ${SELECTED_ANSWERS}    ${empty_list}
    Set Suite Variable    ${PREV_QUESTION_ID}    None
    Take Screenshot

Finaliser Et Fermer
    # Finaliser le questionnaire
    Log    Finalisation du questionnaire    INFO

    # Attendre un peu pour s'assurer que la dernière réponse est bien enregistrée
    Sleep    2s

    # Cliquer sur le bouton de fin
    ${finish_clicked}=    Run Keyword And Return Status
    ...    Click    id=button-finish

    IF    ${finish_clicked}
        Log    Bouton finish cliqué avec succès    INFO
        Sleep    1s

        # Cliquer sur le bouton d'envoi du formulaire
        ${send_clicked}=    Run Keyword And Return Status
        ...    Click    id=send-form

        IF    ${send_clicked}
            Log    Formulaire envoyé avec succès    INFO
            Sleep    2s
        ELSE
            Log    Impossible de cliquer sur send-form    WARN
        END
    ELSE
        Log    Impossible de cliquer sur button-finish    WARN
    END
    # Prendre une capture d'écran finale
    Take Screenshot
    # Fermer le navigateur
    Close Browser
    Log    Navigateur fermé    INFO
