*** Settings ***
Documentation       Keywords transverses :
...                 - Gestion des écrans IHM

Library             Collections
Library             OperatingSystem
Resource            ../resources/common/Keywords.resource
Resource            ../KEYWORD/ase_pages.robot
Resource            ../DATA/Agenda.robot
Library             Browser


*** Variables ***
&{MOIS_DICT}
...             Jan=1
...             Fév=2
...             Mar=3
...             Avr=4
...             Mai=5
...             Juin=6
...             Juil=7
...             Aoû=8
...             Sep=9
...             Oct=10
...             Nov=11
...             Déc=12


*** Keywords ***
Sélectionner Mois
    [Documentation]    Sélectionne le mois dans le calendrier
    [Arguments]    ${mois}
    Select Options By    xpath=//select[@aria-label='Select month']    label    ${mois}

Sélectionner Année
    [Documentation]    Sélectionne l'année dans le calendrier
    [Arguments]    ${année}
    Select Options By    xpath=//select[@aria-label='Select year']    value    ${année}

Mois Num
    [Documentation]    Retourne le numéro du mois correspondant au texte donné
    [Arguments]    ${mois}
    RETURN    ${MOIS_DICT["${mois}"]}

Sélectionner Date Avec Décalage
    [Documentation]    Sélectionne une date relative à aujourd'hui (+ X jours)
    [Arguments]    ${jours_décalage}=0

    # Calculer la date cible
    ${date_actuelle}=    Get Current Date
    ${date_cible}=    Add Time To Date    ${date_actuelle}    ${jours_décalage} days

    # Extraire les composantes de la date
    ${jour}=    Convert Date    ${date_cible}    result_format=%d
    ${jour}=    Evaluate    int('${jour}')    # Utiliser des guillemets pour traiter comme chaîne
    ${mois_num}=    Convert Date    ${date_cible}    result_format=%m
    ${mois_num}=    Evaluate    int('${mois_num}')    # Utiliser des guillemets pour traiter comme chaîne
    ${année}=    Convert Date    ${date_cible}    result_format=%Y

    # Convertir le numéro de mois en nom de mois
    ${mois_nom}=    Trouver Nom Mois    ${mois_num}

    # Utiliser le keyword existant
    ${date}=    Sélectionner Date    ${jour}    ${mois_nom}    ${année}
    RETURN    ${date}

Trouver Nom Mois
    [Documentation]    Retourne le nom du mois correspondant au numéro donné
    [Arguments]    ${mois_num}
    FOR    ${mois}    ${num}    IN    &{MOIS_DICT}
        IF    ${num} == ${mois_num}    RETURN    ${mois}
    END
    Fail    Numéro de mois invalide: ${mois_num}

Sélectionner Date
    [Documentation]    Sélectionne une date dans le calendrier
    [Arguments]    ${jour}    ${mois}    ${année}
    Sélectionner Mois    ${mois}
    Sélectionner Année    ${année}
    ${mois_numero}=    Mois Num    ${mois}
    Click    xpath=//div[@role='gridcell'][@aria-label='${jour}-${mois_numero}-${année}']
    RETURN    ${jour}-${mois_numero}-${année}

Ouvrir Popup Ajouter Evenement
    [Documentation]    Ouvre la popup d'ajout d'événement
    Wait For Elements State    ${popup_ajouter_evenement}[elements][title]    visible
    Browser.Get Text    ${popup_ajouter_evenement}[elements][title]    ==    Ajouter un évènement

Bouton Annuler
    [Documentation]    Clique sur le bouton Annuler dans la popup d'ajout d'événement
    Wait For Elements State    ${popup_ajouter_evenement}[elements][boutons_annuler]    visible
    Click    ${popup_ajouter_evenement}[elements][boutons_annuler]

Bouton Enregistrer
    [Documentation]    Clique sur le bouton Enregistrer dans la popup d'ajout d'événement
    Wait For Elements State    ${popup_ajouter_evenement}[elements][boutons_enregistrer]    visible
    Click    ${popup_ajouter_evenement}[elements][boutons_enregistrer]

Remplir Formulaire
    [Documentation]    Remplit le formulaire d'ajout d'événement
    InputTypeSmartText
    ...    Enter
    ...    Locator=${popup_remplir_evenement}[elements]
    ...    ListInput=${TC1_popup_ajouter_evenement_donnees_mixte}

Calculer Heure Avec Décalage
    [Documentation]    Calcule une heure avec un décalage donné
    [Arguments]    ${heures_décalage}=1    ${minutes_décalage}=0
    # Obtenir l'heure actuelle
    ${date_actuelle}=    Get Current Date
    ${heure_actuelle}=    Convert Date    ${date_actuelle}    result_format=%H
    ${minute_actuelle}=    Convert Date    ${date_actuelle}    result_format=%M
    ${heure_actuelle}=    Convert To Integer    ${heure_actuelle}
    ${minute_actuelle}=    Convert To Integer    ${minute_actuelle}

    # Calculer la nouvelle heure avec le décalage
    ${nouvelle_heure}=    Evaluate    (${heure_actuelle} + ${heures_décalage}) % 24
    ${nouvelle_minute}=    Evaluate    (${minute_actuelle} + ${minutes_décalage}) % 60

    # Ajuster si les minutes dépassent 60
    ${ajout_heure}=    Evaluate    (${minute_actuelle} + ${minutes_décalage}) // 60
    ${nouvelle_heure}=    Evaluate    (${nouvelle_heure} + ${ajout_heure}) % 24
    RETURN    ${nouvelle_heure}    ${nouvelle_minute}

Saisir Heure Dans TimePicker
    [Documentation]    Saisit l'heure dans le timepicker
    [Arguments]    ${timepicker_id}    ${heure}    ${minute}
    # Ouvrir le timepicker inputTimePicker-event-start-time-picker
    Click    id=inputTimePicker-${timepicker_id}
    Wait For Elements State    xpath=//ngb-timepicker    visible

    # Saisir directement les valeurs dans les inputs
    Fill Text    xpath=//ngb-timepicker//input[@aria-label='Hours']    ${heure}
    Fill Text    xpath=//ngb-timepicker//input[@aria-label='Minutes']    ${minute}

Valider Sélection TimePicker
    [Documentation]    Valide la sélection du timepicker
    ${ok_exists}=    browser.Get Element Count    xpath=//button[contains(text(),'OK')]
    IF    ${ok_exists} > 0
        Click    xpath=//button[contains(text(),'OK')]
    ELSE
        Press Keys    xpath=//ngb-timepicker//input[@aria-label='Minutes']    Enter
    END

Sélectionner Heure Automatique
    [Documentation]    Sélectionne une heure basée sur l'heure actuelle avec décalage
    [Arguments]    ${timepicker_id}    ${heures_décalage}=1    ${minutes_décalage}=0

    # Calculer l'heure avec décalage
    ${nouvelle_heure}    ${nouvelle_minute}=    Calculer Heure Avec Décalage
    ...    ${heures_décalage}
    ...    ${minutes_décalage}

    # Saisir l'heure dans le timepicker
    Saisir Heure Dans TimePicker    ${timepicker_id}    ${nouvelle_heure}    ${nouvelle_minute}

    # Valider la sélection
    Valider Sélection TimePicker

    # Formater et retourner l'heure sélectionnée
    ${heure_formatée}=    Evaluate    f"{${nouvelle_heure}:02d}:{${nouvelle_minute}:02d}"
    Click    //form[@id='new-event-form']
    RETURN    ${heure_formatée}

Naviguer Vers Jour Dans Calendrier
    [Documentation]    Navigue vers un jour spécifique dans le calendrier
    [Arguments]    ${jour}    ${mois}
    # Attendre que le calendrier soit chargé
    Wait For Elements State    xpath=//div[contains(@class, 'fc-view-harness')]    visible

    # Récupérer le mois actuel affiché
    ${mois_titre}=    Get Text    xpath=//h2[contains(@class, 'fc-toolbar-title')]
    ${mois_actuel}=    Convert Mois Nom Vers Numero    ${mois_titre}

    # Naviguer vers le mois désiré
    Naviguer Vers Mois    ${mois}    ${mois_actuel}

    # Trouver la cellule qui correspond au jour spécifié et attendre qu'elle soit visible
    ${locator_jour}=    Set Variable
    ...    xpath=//td[contains(@class, 'fc-day') and not(contains(@class, 'fc-day-other'))]//a[contains(@class, 'fc-daygrid-day-number') and text()='${jour}']
    Wait For Elements State    ${locator_jour}    visible

    RETURN    ${locator_jour}

Cliquer Sur Reunion Si Presente
    [Documentation]    Vérifie si une réunion existe pour le jour donné et clique dessus
    [Arguments]    ${locator_jour}    ${jour}    ${mois}
    # Trouver la cellule parent du jour
    ${cell_locator}=    Set Variable
    ...    xpath=//a[contains(@class, 'fc-daygrid-day-number') and text()='${jour}']/ancestor::td[contains(@class, 'fc-daygrid-day') and not(contains(@class, 'fc-day-other'))]
    Wait For Elements State    ${cell_locator}//div[contains(@class, 'fc-daygrid-event-harness')]    visible
    # Vérifier s'il y a des événements pour ce jour
    ${evenements_present}=    Browser.Get Element Count
    ...    ${cell_locator}//div[contains(@class, 'fc-daygrid-event-harness')]

    # Si des événements existent, cliquer sur le premier
    IF    ${evenements_present} > 0
        Click    ${cell_locator}//div[contains(@class, 'fc-daygrid-event-harness')][1]
        Log    Réunion trouvée et cliquée pour le jour ${jour}/${mois}
    ELSE
        # Si aucun événement n'est trouvé, cliquer sur le jour lui-même
        Click    ${locator_jour}
        Log    Aucune réunion trouvée pour le jour ${jour}/${mois}. Clic sur le jour effectué.
    END

Rechercher Et Cliquer Sur Reunion
    [Documentation]    Recherche une réunion par jour et mois et clique dessus
    [Arguments]    ${jour}    ${mois}
    ${locator_jour}=    Naviguer Vers Jour Dans Calendrier    ${jour}    ${mois}
    Cliquer Sur Reunion Si Presente    ${locator_jour}    ${jour}    mois=${mois}

Naviguer Vers Mois
    [Documentation]    Navigue vers le mois spécifié en utilisant les boutons de navigation
    [Arguments]    ${mois_cible}    ${mois_actuel}

    # Convertir les mois en nombres pour la comparaison
    ${mois_cible}=    Convert To Integer    ${mois_cible}
    ${mois_actuel}=    Convert To Integer    ${mois_actuel}

    # Calculer la différence entre les mois
    ${diff}=    Evaluate    (${mois_cible} - ${mois_actuel}) % 12

    # Si la différence est supérieure à 6, c'est plus rapide d'aller dans l'autre sens
    IF    ${diff} > 6
        ${diff}=    Evaluate    ${diff} - 12
    END

    # Naviguer en avant ou en arrière selon la différence
    IF    ${diff} > 0
        # Naviguer vers le mois suivant ${diff} fois
        FOR    ${i}    IN RANGE    ${diff}
            Click    xpath=//button[contains(@class, 'fc-next-button')]
            Sleep    0.5s
        END
    ELSE IF    ${diff} < 0
        # Naviguer vers le mois précédent ${-diff} fois
        ${abs_diff}=    Evaluate    abs(${diff})
        FOR    ${i}    IN RANGE    ${abs_diff}
            Click    xpath=//button[contains(@class, 'fc-prev-button')]
            Sleep    0.5s
        END
    END

Convert Mois Nom Vers Numero
    [Documentation]    Convertit le nom du mois (texte) en numéro de mois (1-12)
    [Arguments]    ${mois_texte}

    # Convertir en minuscules
    ${mois_texte_lower}=    Convert To Lower Case    ${mois_texte}

    # Dictionnaire de correspondance entre noms de mois en français et numéros
    &{mois_map}=    Create Dictionary
    ...    janvier=1    février=2    mars=3    avril=4    mai=5    juin=6
    ...    juillet=7    août=8    septembre=9    octobre=10    novembre=11    décembre=12

    # Chercher le mois dans le dictionnaire
    FOR    ${mois}    ${numero}    IN    &{mois_map}
        IF    '${mois}' in '${mois_texte_lower}'    RETURN    ${numero}
    END

    # Si aucun mois n'est trouvé
    Log    Mois non reconnu: ${mois_texte_lower}
    RETURN    0

Extraire Jour Et Mois
    [Documentation]    Extrait le jour et le mois d'une chaîne de date au format "jour-mois-année"
    [Arguments]    ${date_string}
    ${parts}=    Split String    ${date_string}    -
    ${jour}=    Get From List    ${parts}    0
    ${mois}=    Get From List    ${parts}    1
    RETURN    ${jour}    ${mois}

Supprimer Evenement
    [Documentation]    Supprime un événement du calendrier
    [Arguments]    ${jour}    ${mois}    ${id_popup_supprimer_evenement}
    # Naviguer vers le jour dans le calendrier
    ${locator_jour}=    Naviguer Vers Jour Dans Calendrier    ${jour}    ${mois}

    Wait For Elements State    ${popup_evenement_details}[elements][bouton_supprimer]    visible
    Click    ${popup_evenement_details}[elements][bouton_supprimer]

    # Vérifier si la popup de confirmation de suppression est visible
    Wait For Elements State    ${id_popup_supprimer_evenement}    visible
    Click    ${id_popup_supprimer_evenement}

Accéder Espace Agenda
    [Documentation]    Accède à l'espace enfant en cliquant sur le bouton correspondant
    Wait For Elements State    ${menu_burger}[elements][agenda]    visible
    Click    ${menu_burger}[elements][agenda]
    Click    "Ajouter un événement"

Verifier Informations Evenement
    [Documentation]    Vérifie les informations d'un événement dans le calendrier
    [Arguments]    ${locator}    ${informations}    ${heure_debut}    ${heure_fin}

    # Convertir le format HH:MM vers HHhMM si nécessaire
    IF    ":" in "${heure_debut}"
        ${heure_debut_formatee}=    Convert Format Heure    ${heure_debut}
    ELSE
        ${heure_debut_formatee}=    Set Variable    ${heure_debut}
    END

    IF    ":" in "${heure_fin}"
        ${heure_fin_formatee}=    Convert Format Heure    ${heure_fin}
    ELSE
        ${heure_fin_formatee}=    Set Variable    ${heure_fin}
    END

    ${nouvelle_valeur}=    Set Variable    De ${heure_debut_formatee} à ${heure_fin_formatee}
    Set To Dictionary    ${POPUP_EVENEMENT_INFORMATIONS}    calendrier=${nouvelle_valeur}
    Verification Libelles    ${informations}    List_Locators=${locator}

Convert Format Heure
    [Documentation]    Convertit le format d'heure de HH:MM vers HHhMM
    [Arguments]    ${heure}
    ${heure_parts}=    Split String    ${heure}    :
    ${h}=    Get From List    ${heure_parts}    0
    ${m}=    Get From List    ${heure_parts}    1
    ${heure_formatee}=    Set Variable    ${h}h${m}
    RETURN    ${heure_formatee}
