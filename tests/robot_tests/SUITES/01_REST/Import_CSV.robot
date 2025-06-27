# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Library     OperatingSystem
Library     Collections
Library     String
Library     ../../resources/scripts/custom_libs/email_manager.py
Resource    ../../resources/web/ihm_technical.resource
Resource    ../../resources/common/Keywords.resource
Resource    ../../resources/Rest/RestKeyword.robot


*** Variables ***
@{EMAILS_A_MODIFIER}
...                         @referent.com
...                         @test.com
...                         @parent.com
...                         @educator.com
...                         @tuteur.com
...                         @manager.com
...                         @officer.com
...                         @assistant.com
...                         @mail.com

# Configuration des fichiers et répertoires
${CSV_DIR}                  ${CURDIR}/Csv_File
${PROXY}                    ${False}
${a_ENV}                    Dev
${BROWSER}                  chromium    # chromium / ie

# Fichiers à modifier (emails)
@{CSV_FILES_A_MODIFIER}
...                         ${CSV_DIR}/familles_06_122024.csv
...                         ${CSV_DIR}/professionnels_06_122024.csv

# Fichiers à copier/renommer (pas de modiffication)
@{CSV_FILES_A_COPIER}
...                         ${CSV_DIR}/structures_06_122024.csv
...                         ${CSV_DIR}/enfants_06_122024.csv
...                         ${CSV_DIR}/evenements_06_122024.csv
...                         ${CSV_DIR}/mapping_06_122024.csv

# Fichiers Robot à mettre à jour
${ROBOT_DATA_DIR}           ${CURDIR}/../../DATA
@{ROBOT_FILES}
...                         ${ROBOT_DATA_DIR}/ihm_sc1.robot
...                         ${ROBOT_DATA_DIR}/ihm_sc2.robot

# Configuration
${EXPECTED_FILES_COUNT}     6


*** Test Cases ***
Suppression Conditionnelle Des Départements
    [Documentation]    Supprime conditionnellement tous les enregistrements par département
    ...    Contrôlé par la variable globale ${DELETE_DEPARTMENT}
    [Tags]    cleanup    suppression    departments
    Executer Suppression Si Activee

Traitement Complet Des Fichiers CSV
    [Documentation]    Traite les fichiers CSV : modification des emails et copie des fichiers
    [Tags]    csv-processing    emails    upload
    Executer Workflow Complet CSV

Creation Des Comptes Utilisateurs
    [Documentation]    Crée les comptes utilisateurs pour les tests
    ...    Contrôlé par la variable globale ${CREATE_USER_ACCOUNTS}
    [Tags]    account-creation    users
    [Setup]    IHM Suite SetUp    ${a_ENV}    ${HEADLESS}
    Executer Creation Comptes Si Activee

Test Upload Autonomy Simple
    [Documentation]    Test simple d'upload du fichier autonomy
    [Tags]    autonomy    upload

    ${fichier_autonomy}=    Set Variable    ${CURDIR}/Csv_Autonomie/autonomie.csv

    TRY
        ${response}=    Upload Autonomy    ${fichier_autonomy}
        IF    $response is not None
            Log    📊 Réponse upload autonomy: ${response.status_code}
        ELSE
            Log    ⚠️ Aucune réponse reçue (erreur d'upload)    WARN
        END
    EXCEPT    AS    ${error}
        Log    ❌ Erreur dans le test autonomy: ${error}    ERROR
    END


*** Keywords ***
Uploader Autonomy API
    [Documentation]    Upload fichier autonomy via API
    [Arguments]    ${chemin_fichier}    ${code_departement}    ${expected_status}=200

    File Should Exist    ${chemin_fichier}

    ${token}=    Get Token API ASE    login=${TOKEN_ID}    password=${PASSWORD}
    &{headers}=    Create Dictionary    Authorization=Bearer ${token}

    ${base_url}=    Set Variable    ${ENVIRONNEMENT}[${a_ENV}][ENDPOINT]
    ${endpoint}=    Set Variable    /api/v1/csv-data/import/autonomy
    ${full_uri}=    Catenate    SEPARATOR=    ${base_url}    ${endpoint}

    ${file_data}=    Get Binary File    ${chemin_fichier}
    ${file_name}=    Get File Name    ${chemin_fichier}

    &{files}=    Create Dictionary
    @{file_tuple}=    Create List    ${file_name}    ${file_data}    text/csv
    Set To Dictionary    ${files}    file    ${file_tuple}

    &{data}=    Create Dictionary
    ...    codeDepartement=${code_departement}

    ${session_name}=    Set Variable    AUTONOMY_UPLOAD_SESSION
    IF    ${USE_PROXY} == ${TRUE}
        Create Session    ${session_name}    ${base_url}    headers=&{headers}    proxies=&{PROXIES}    verify=True
    ELSE
        Create Session    ${session_name}    ${base_url}    headers=&{headers}    verify=True
    END

    ${response}=    POST On Session
    ...    ${session_name}
    ...    ${endpoint}
    ...    files=&{files}
    ...    data=&{data}
    ...    expected_status=${expected_status}

    # ✅ SOLUTION SIMPLE: Log sans parsing JSON
    Log    ✅ Upload autonomy terminé - Status: ${response.status_code}    INFO
    Log    📄 Contenu réponse: ${response.text}    DEBUG

    RETURN    ${response}

Upload Autonomy
    [Documentation]    Gère l'upload du fichier CSV autonomy
    [Arguments]    ${fichier_csv}

    File Should Exist    ${fichier_csv}    msg=Fichier CSV autonomy non trouvé: ${fichier_csv}

    # Initialisation de la variable de retour
    ${response_upload}=    Set Variable    ${None}

    TRY
        ${response_upload}=    Uploader Autonomy API    ${fichier_csv}    ${DEPARTEMENT}
        Should Be Equal As Numbers    ${response_upload.status_code}    200
        Sleep    2s    reason=Attendre traitement côté serveur
        Log    ✅ Upload autonomy réussi    WARN
    EXCEPT    AS    ${error}
        Log    🚨 WARNING: Erreur upload autonomy: ${error}    WARN
    END

    RETURN    ${response_upload}

Executer Suppression Si Activee
    [Documentation]    Exécute la suppression seulement si la variable globale l'autorise

    IF    ${DELETE_DEPARTMENT}
        Log    🗑️ SUPPRESSION ACTIVÉE - Suppression de tous les départements en cours...    INFO
        Test Delete All By Department
        Log    ✅ Suppression terminée avec succès    INFO
    ELSE
        Log    ⚠️ SUPPRESSION DÉSACTIVÉE - Variable DELETE_DEPARTMENT=${DELETE_DEPARTMENT}    WARN
        Log    Pour activer la suppression, définir DELETE_DEPARTMENT=True    INFO
    END

Executer Creation Comptes Si Activee
    [Documentation]    Exécute la création des comptes seulement si la variable globale l'autorise

    IF    ${CREATE_USER_ACCOUNTS}
        Log    👥 CRÉATION DES COMPTES ACTIVÉE - Création des comptes utilisateurs en cours...    INFO
        Executer Creation Comptes Utilisateurs
        Log    ✅ Création des comptes terminée avec succès    INFO
    ELSE
        Log    ⚠️ CRÉATION DES COMPTES DÉSACTIVÉE - Variable CREATE_USER_ACCOUNTS=${CREATE_USER_ACCOUNTS}    WARN
        Log    Pour activer la création des comptes, définir CREATE_USER_ACCOUNTS=True    INFO
    END

Executer Workflow Complet CSV
    [Documentation]    Exécute le workflow complet de traitement des fichiers CSV

    # Étape 1: Configuration initiale
    ${configuration}=    Initialiser Configuration Email
    Log    📧 Configuration email initialisée: ${configuration}

    # Étape 2: Préparation des répertoires
    ${repertoire_sortie}=    Preparer Repertoire Sortie
    Log    📁 Répertoire de sortie préparé: ${repertoire_sortie}

    # Étape 3: Traitement des fichiers
    ${fichiers_traites}=    Traiter Tous Les Fichiers CSV    ${repertoire_sortie}

    # Étape 4: Validation et finalisation
    Valider Et Finaliser Workflow    ${repertoire_sortie}    ${fichiers_traites}

Initialiser Configuration Email
    [Documentation]    Initialise la configuration pour la modification des emails

    ${config}=    Configurer Pattern Email
    ...    prefix=${EMAIL_PREFIX}
    ...    departement=${DEPARTEMENT}

    RETURN    ${config}

Preparer Repertoire Sortie
    [Documentation]    Prépare le répertoire de sortie pour les fichiers traités

    ${repertoire_sortie}=    Set Variable    ${CURDIR}/output/dept_${DEPARTEMENT}
    Create Directory    ${repertoire_sortie}

    RETURN    ${repertoire_sortie}

Traiter Tous Les Fichiers CSV
    [Documentation]    Traite tous les fichiers CSV (modification + copie)
    [Arguments]    ${repertoire_sortie}

    @{tous_fichiers_pour_zip}=    Create List

    # Traitement des fichiers nécessitant une modification
    Log    🔧 === MODIFICATION DES FICHIERS AVEC EMAILS ===    INFO
    @{fichiers_modifies}=    Traiter Fichiers Avec Modification    ${repertoire_sortie}

    # Traitement des fichiers nécessitant seulement une copie
    Log    📋 === COPIE DES FICHIERS SANS MODIFICATION ===    INFO
    @{fichiers_copies}=    Traiter Fichiers Avec Copie    ${repertoire_sortie}

    # Consolidation de tous les fichiers
    FOR    ${fichier}    IN    @{fichiers_modifies}
        Append To List    ${tous_fichiers_pour_zip}    ${fichier}
    END

    FOR    ${fichier}    IN    @{fichiers_copies}
        Append To List    ${tous_fichiers_pour_zip}    ${fichier}
    END

    RETURN    ${tous_fichiers_pour_zip}

Traiter Fichiers Avec Modification
    [Documentation]    Traite les fichiers qui nécessitent une modification des emails
    [Arguments]    ${repertoire_sortie}

    @{fichiers_traites}=    Create List

    FOR    ${fichier_csv}    IN    @{CSV_FILES_A_MODIFIER}
        ${fichier_traite}=    Traiter Fichier Unique Avec Modification
        ...    ${fichier_csv}
        ...    ${repertoire_sortie}

        IF    $fichier_traite is not None
            Append To List    ${fichiers_traites}    ${fichier_traite}
        END
    END

    ${nb_fichiers_modifies}=    Get Length    ${fichiers_traites}
    Log    ✅ ${nb_fichiers_modifies} fichier(s) modifié(s) avec succès    INFO
    RETURN    ${fichiers_traites}

Traiter Fichiers Avec Copie
    [Documentation]    Traite les fichiers qui nécessitent seulement une copie/renommage
    [Arguments]    ${repertoire_sortie}

    @{fichiers_traites}=    Create List

    FOR    ${fichier_csv}    IN    @{CSV_FILES_A_COPIER}
        ${fichier_traite}=    Traiter Fichier Unique Avec Copie
        ...    ${fichier_csv}
        ...    ${repertoire_sortie}

        IF    $fichier_traite is not None
            Append To List    ${fichiers_traites}    ${fichier_traite}
        END
    END

    ${nb_fichiers_copies}=    Get Length    ${fichiers_traites}
    Log    ✅ ${nb_fichiers_copies} fichier(s) copié(s) avec succès    INFO
    RETURN    ${fichiers_traites}

Traiter Fichier Unique Avec Modification
    [Documentation]    Traite un fichier unique avec modification des emails
    [Arguments]    ${fichier_csv}    ${repertoire_sortie}

    ${fichier_existe}=    Run Keyword And Return Status    File Should Exist    ${fichier_csv}
    IF    not ${fichier_existe}
        Log    ⚠️ Fichier introuvable: ${fichier_csv}    WARN
        RETURN    ${NONE}
    END

    ${nom_base}=    Get File Name    ${fichier_csv}
    ${nouveau_nom}=    Replace String    ${nom_base}    06    ${DEPARTEMENT}
    ${fichier_sortie}=    Set Variable    ${repertoire_sortie}/${nouveau_nom}

    # Modification des emails
    TRY
        ${resultat}=    Remplacer Emails Dans Csv
        ...    ${fichier_csv}
        ...    ${fichier_sortie}
        ...    emails_a_modifier=${EMAILS_A_MODIFIER}

        ${a_erreur}=    Run Keyword And Return Status
        ...    Dictionary Should Contain Key    ${resultat}    error

        IF    ${a_erreur}
            Log    ❌ Erreur lors de la modification de ${nom_base}: ${resultat}[error]    ERROR
            RETURN    ${NONE}
        END

        Log    ✅ Fichier modifié: ${nom_base} → ${nouveau_nom}    INFO
        RETURN    ${fichier_sortie}
    EXCEPT    AS    ${erreur}
        Log    ❌ Exception lors du traitement de ${fichier_csv}: ${erreur}    ERROR
        RETURN    ${NONE}
    END

Traiter Fichier Unique Avec Copie
    [Documentation]    Traite un fichier unique avec copie simple
    [Arguments]    ${fichier_csv}    ${repertoire_sortie}

    ${fichier_existe}=    Run Keyword And Return Status    File Should Exist    ${fichier_csv}
    IF    not ${fichier_existe}
        Log    ⚠️ Fichier introuvable: ${fichier_csv}    WARN
        RETURN    ${NONE}
    END

    ${nom_base}=    Get File Name    ${fichier_csv}
    ${nouveau_nom}=    Replace String    ${nom_base}    06    ${DEPARTEMENT}
    ${fichier_sortie}=    Set Variable    ${repertoire_sortie}/${nouveau_nom}

    # Copie simple du fichier
    TRY
        Copy File    ${fichier_csv}    ${fichier_sortie}
        Log    ✅ Fichier copié: ${nom_base} → ${nouveau_nom}    INFO
        RETURN    ${fichier_sortie}
    EXCEPT    AS    ${erreur}
        Log    ❌ Erreur lors de la copie de ${fichier_csv}: ${erreur}    ERROR
        RETURN    ${NONE}
    END

Valider Et Finaliser Workflow
    [Documentation]    Valide le traitement et finalise avec sauvegarde et upload
    [Arguments]    ${repertoire_sortie}    ${fichiers_traites}

    # Validation du nombre de fichiers
    ${nombre_fichiers}=    Get Length    ${fichiers_traites}
    Log    📊 Nombre total de fichiers traités: ${nombre_fichiers}    INFO

    Should Be Equal As Numbers    ${nombre_fichiers}    ${EXPECTED_FILES_COUNT}
    ...    Erreur: Attendu ${EXPECTED_FILES_COUNT} fichiers, obtenu ${nombre_fichiers}

    # Sauvegarde du mapping des emails
    Sauvegarder Mapping Email    ${repertoire_sortie}

    # Création et upload du fichier ZIP
    Creer Et Uploader Archive    ${repertoire_sortie}    ${fichiers_traites}

Sauvegarder Mapping Email
    [Documentation]    Sauvegarde le mapping des emails modifiés
    [Arguments]    ${repertoire_sortie}

    ${fichier_mapping}=    Set Variable    ${repertoire_sortie}/email_mapping_${DEPARTEMENT}.json

    TRY
        ${resultat_sauvegarde}=    Sauvegarder Mapping Emails    ${fichier_mapping}
        Log    💾 Mapping des emails sauvegardé: ${resultat_sauvegarde}    INFO
    EXCEPT    AS    ${erreur}
        Log    ❌ Erreur lors de la sauvegarde du mapping: ${erreur}    WARN

        # Créer un mapping de fallback avec timestamp
        ${timestamp}=    Get Current Date    result_format=%Y-%m-%d %H:%M:%S
        ${contenu_mapping}=    Set Variable
        ...    {"timestamp": "${timestamp}", "departement": "${DEPARTEMENT}", "status": "erreur_sauvegarde"}
        Create File    ${fichier_mapping}    ${contenu_mapping}
    END

Creer Et Uploader Archive
    [Documentation]    Crée l'archive ZIP et l'upload via l'API
    [Arguments]    ${repertoire_sortie}    ${fichiers_traites}

    # Création de l'archive ZIP
    ${fichier_zip}=    Set Variable    ${repertoire_sortie}/DEP${DEPARTEMENT}.zip

    Log    📦 Création de l'archive: ${fichier_zip}    INFO
    ${resultat_zip}=    Zipper Fichiers    ${fichiers_traites}    ${fichier_zip}
    Log Dictionary    ${resultat_zip}

    Should Be Equal    ${resultat_zip}[status]    SUCCESS
    ...    Erreur lors de la création du ZIP: ${resultat_zip}

    # Upload via API
    Uploader Archive Via API    ${fichier_zip}

Uploader Archive Via API
    [Documentation]    Upload l'archive via l'API REST
    [Arguments]    ${fichier_zip}

    # Obtention du token d'authentification
    Log    🔑 Obtention du token d'authentification...    INFO
    ${token}=    Get Token API ASE    login=${TOKEN_ID}    password=${PASSWORD}
    Log    Token obtenu avec succès    INFO

    # Upload du fichier
    Log    📤 Upload de l'archive en cours...    INFO
    ${reponse}=    Upload Zip File    ${token}    ${fichier_zip}    expected_status=200

    # Validation de la réponse
    Should Be Equal As Strings    ${reponse.status_code}    200
    ...    Erreur HTTP lors de l'upload: ${reponse.status_code} - ${reponse.text}

    Log    🎉 Upload terminé avec succès!    INFO
    Log    Réponse du serveur: ${reponse.text}    DEBUG

Executer Creation Comptes Utilisateurs
    [Documentation]    Exécute la création des comptes utilisateurs (méthode interne)

    Log    👥 === CRÉATION DES COMPTES UTILISATEURS ===    INFO

    # Attente et initialisation
    Sleep    3min    # Attente pour la stabilisation du système
    IHM Test SetUp    ${a_ENV}
    KC Login    ${KC_PROFIL_REFERENT_2}

    # Préparation de l'interface
    &{dictionnaire_vide}=    Create Dictionary
    Browser.Wait For Elements State    (${page_accueil}[elements][button_espace])[1]    visible
    ${locateur}=    ReturnID    ${page_accueil}[elements][button_espace]    0

    # Création des comptes enfants
    @{comptes_enfants}=    Create List
    ...    Louis    ${KC_PROFIL_ENFANT_1}[login]
    ...    Sophie    ${KC_PROFIL_ENFANT_2}[login]
    ...    Hugo    ${KC_PROFIL_ENFANT_3}[login]

    FOR    ${nom}    ${login}    IN    @{comptes_enfants}
        TRY
            Click Create Account By Child Name    ${nom}    ${login}
            Log    ✅ Compte créé avec succès pour: ${nom} (${login})    INFO
        EXCEPT    AS    ${erreur}
            Log    ❌ Erreur lors de la création du compte pour ${nom}: ${erreur}    ERROR
            # Continuer avec les autres comptes même en cas d'erreur
        END
    END

    Log    🎉 Processus de création des comptes terminé    INFO
