# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

# *** Settings ***
# Documentation       Tests de la matrice de droits - Upload CSV et vérification visuelle

# Library             Browser
# Library             Collections
# Library             String
# Library             OperatingSystem
# Resource            ../../resources/web/ihm_technical.resource
# Resource            ../../resources/Rest/RestKeyword.robot
# Resource            ../../KEYWORD/ase_pages.robot

# Suite Setup         IHM Suite SetUp    ${a_ENV}    ${HEADLESS}


# *** Variables ***
# ${a_ENV}                    Dev
# ${BROWSER}                  chromium
# ${HEADLESS}                 False
# ${PROXY}                    False
# ${DEPARTEMENT}              88

# # Configuration des profils
# @{PROFILS_UTILISATEUR}
# ...                         Jeune
# ...                         Jeune_Majeur
# ...                         Famille
# ...                         Tuteur
# ...                         Assistant_familial
# ...                         Educateur
# ...                         Responsable_territoire
# ...                         Responsable_adjoint_territoire
# ...                         Referent_ase
# ...                         Gestionnaire_administratif
# ...                         Delegue_ASE
# ...                         Direction_departementale
# ...                         Gestionnaire_de_structure
# ...                         Tiers_de_confiance

# &{PROFIL_CREDENTIALS}
# ...                         Referent_ase=${KC_PROFIL_REFERENT_2}

# # Mapping des index dans le tableau HTML (fixe)
# &{MAPPING_PROFILS_HTML}
# ...                         Jeune=1
# ...                         Jeune_Majeur=2
# ...                         Famille=3
# ...                         Tuteur=4
# ...                         Assistant_familial=5
# ...                         Educateur=6
# ...                         Responsable_territoire=7
# ...                         Responsable_adjoint_territoire=8
# ...                         Referent_ase=9
# ...                         Gestionnaire_administratif=10
# ...                         Delegue_ASE=11
# ...                         Direction_departementale=12
# ...                         Gestionnaire_de_structure=13
# ...                         Tiers_de_confiance=14


# *** Test Cases ***
# Test Upload Et Verification Matrice Droits Complete
#     [Documentation]    Test complet: Upload CSV + vérification
#     [Tags]    matrice-droits    integration    api    ui

#     ${fichier_csv}=    Set Variable    ${CURDIR}/matrice_droit/test_droit.csv
#     ${dictionnaire_matrice}=    Executer Upload Et Parsing    ${fichier_csv}

#     IHM Test SetUp    ${a_ENV}
#     KC Login    ${KC_PROFIL_REFERENT_2}

#     TRY
#         Naviguer Vers Page Droits
#         Verifier Matrice Droits Tous Profils    ${dictionnaire_matrice}
#     FINALLY
#         IHM Test Teardown
#     END

# Test Verification Avec Warnings Detailles
#     [Documentation]    Test avec warnings détaillés et statistiques
#     [Tags]    warnings    coherence    detaille

#     ${fichier_csv}=    Set Variable    ${CURDIR}/matrice_droit/test_droit.csv
#     ${dictionnaire_matrice}=    Executer Upload Et Parsing    ${fichier_csv}

#     IHM Test SetUp    ${a_ENV}
#     KC Login    ${KC_PROFIL_REFERENT_2}

#     TRY
#         Naviguer Vers Page Droits
#         ${stats}=    Verifier Tous Profils Avec Stats    ${dictionnaire_matrice}
#         Afficher Bilan Final    ${stats}
#     FINALLY
#         IHM Test Teardown
#     END


# *** Keywords ***
# # =============================================================================
# # SECTION 1: PARSING ET UPLOAD
# # =============================================================================

# Executer Upload Et Parsing
#     [Documentation]    Gère l'upload et le parsing du fichier CSV
#     [Arguments]    ${fichier_csv}

#     File Should Exist    ${fichier_csv}    msg=Fichier CSV non trouvé: ${fichier_csv}

#     ${dictionnaire_matrice}=    Parser Matrice Droits CSV    ${fichier_csv}

#     TRY
#         ${response_upload}=    Uploader Matrice Droits API    ${fichier_csv}    ${DEPARTEMENT}
#         Should Be Equal As Numbers    ${response_upload.status_code}    200
#         Sleep    5s    reason=Attendre traitement côté serveur
#         Log    ✅ Upload réussi    WARN
#     EXCEPT    AS    ${error}
#         Log    🚨 WARNING: Erreur upload: ${error}    WARN
#     END

#     RETURN    ${dictionnaire_matrice}

# Parser Matrice Droits CSV
#     [Documentation]    Parse le fichier CSV avec mapping dynamique
#     [Arguments]    ${chemin_fichier}

#     ${contenu}=    Get File    ${chemin_fichier}
#     ${lignes}=    Split To Lines    ${contenu}

#     ${header}=    Get From List    ${lignes}    0
#     ${profils_csv}=    Split String    ${header}    ;
#     Remove From List    ${profils_csv}    0

#     ${permissions_csv_presentes}=    Extraire Permissions CSV    ${lignes}
#     ${matrice}=    Creer Matrice Permissions    ${lignes}    ${profils_csv}
#     ${permissions_groupees}=    Grouper Permissions Par Base    ${matrice}    ${permissions_csv_presentes}

#     &{result}=    Create Dictionary
#     ...    permissions_individuelles=${matrice}
#     ...    permissions_groupees=${permissions_groupees}
#     ...    permissions_csv_presentes=${permissions_csv_presentes}

#     RETURN    ${result}

# Extraire Permissions CSV
#     [Documentation]    Extrait toutes les permissions présentes dans le CSV
#     [Arguments]    ${lignes}

#     @{permissions_csv_presentes}=    Create List
#     FOR    ${ligne}    IN    @{lignes}[1:]
#         IF    '${ligne}' == ''    CONTINUE
#         ${elements}=    Split String    ${ligne}    ;
#         ${permission}=    Get From List    ${elements}    0
#         IF    '${permission}' != ''
#             Append To List    ${permissions_csv_presentes}    ${permission}
#         END
#     END

#     Log    📋 Permissions présentes dans le CSV: ${permissions_csv_presentes}
#     RETURN    ${permissions_csv_presentes}

# Creer Matrice Permissions
#     [Documentation]    Crée la matrice des permissions avec mapping CSV→HTML
#     [Arguments]    ${lignes}    ${profils_csv}

#     &{matrice}=    Create Dictionary

#     FOR    ${ligne}    IN    @{lignes}[1:]
#         IF    '${ligne}' == ''    CONTINUE

#         ${elements}=    Split String    ${ligne}    ;
#         ${permission}=    Get From List    ${elements}    0
#         IF    '${permission}' == ''    CONTINUE

#         ${permission_a_des_droits}=    Permission A Des Droits    ${elements}
#         IF    not ${permission_a_des_droits}    CONTINUE

#         ${droits_permission_html}=    Mapper Droits CSV Vers HTML    ${elements}    ${profils_csv}
#         Set To Dictionary    ${matrice}    ${permission}    ${droits_permission_html}
#     END

#     RETURN    ${matrice}

# Permission A Des Droits
#     [Documentation]    Vérifie si une permission a au moins un droit accordé
#     [Arguments]    ${elements}

#     ${nb_elements}=    Get Length    ${elements}
#     FOR    ${i}    IN RANGE    1    ${nb_elements}
#         ${valeur}=    Get From List    ${elements}    ${i}
#         IF    '${valeur}' == '1'    RETURN    ${True}
#     END
#     RETURN    ${False}

# Mapper Droits CSV Vers HTML
#     [Documentation]    Mappe les droits du CSV vers l'ordre HTML
#     [Arguments]    ${elements}    ${profils_csv}

#     &{droits_permission_html}=    Create Dictionary

#     FOR    ${profil_html}    IN    @{PROFILS_UTILISATEUR}
#         ${droit_final}=    Set Variable    ${False}

#         FOR    ${i}    ${profil_csv}    IN ENUMERATE    @{profils_csv}
#             IF    '${profil_csv}' == '${profil_html}'
#                 ${csv_index}=    Evaluate    ${i} + 1
#                 ${nb_elements_total}=    Get Length    ${elements}

#                 IF    ${csv_index} < ${nb_elements_total}
#                     ${droit_csv}=    Get From List    ${elements}    ${csv_index}
#                     IF    "${droit_csv}" == "1"
#                         ${droit_final}=    Set Variable    ${True}
#                     END
#                 END
#                 BREAK
#             END
#         END

#         Set To Dictionary    ${droits_permission_html}    ${profil_html}    ${droit_final}
#     END

#     RETURN    ${droits_permission_html}

# Grouper Permissions Par Base
#     [Documentation]    Groupe les permissions par permission de base
#     [Arguments]    ${matrice}    ${permissions_csv_presentes}

#     &{permissions_bases}=    Create Dictionary
#     ${permissions_keys}=    Get Dictionary Keys    ${matrice}

#     FOR    ${permission}    IN    @{permissions_keys}
#         ${permission_base}    ${type_droit}=    Extraire Base Et Type    ${permission}

#         IF    '${type_droit}' != ''
#             ${permission_base_exists}=    Run Keyword And Return Status
#             ...    Dictionary Should Contain Key    ${permissions_bases}    ${permission_base}

#             IF    not ${permission_base_exists}
#                 &{nouvelle_base}=    Create Dictionary
#                 Set To Dictionary    ${permissions_bases}    ${permission_base}    ${nouvelle_base}
#             END

#             ${base_dict}=    Get From Dictionary    ${permissions_bases}    ${permission_base}
#             ${droits_permission}=    Get From Dictionary    ${matrice}    ${permission}
#             Set To Dictionary    ${base_dict}    ${type_droit}    ${droits_permission}
#         END
#     END

#     RETURN    ${permissions_bases}

# Extraire Base Et Type
#     [Documentation]    Extrait la permission de base et le type de droit
#     [Arguments]    ${permission}

#     ${permission_base}=    Set Variable    ${permission}
#     ${type_droit}=    Set Variable    ${EMPTY}

#     IF    '${permission}'.endswith('_VIEW')
#         ${permission_base}=    Replace String    ${permission}    _VIEW    ${EMPTY}
#         ${type_droit}=    Set Variable    VIEW
#     ELSE IF    '${permission}'.endswith('_EDIT')
#         ${permission_base}=    Replace String    ${permission}    _EDIT    ${EMPTY}
#         ${type_droit}=    Set Variable    EDIT
#     ELSE IF    '${permission}'.endswith('_DELETE')
#         ${permission_base}=    Replace String    ${permission}    _DELETE    ${EMPTY}
#         ${type_droit}=    Set Variable    DELETE
#     END

#     RETURN    ${permission_base}    ${type_droit}

# # =============================================================================
# # SECTION 2: UPLOAD API
# # =============================================================================

# Uploader Matrice Droits API
#     [Documentation]    Upload matrice de droits via API
#     [Arguments]    ${chemin_fichier}    ${code_departement}    ${expected_status}=200

#     File Should Exist    ${chemin_fichier}

#     ${token}=    Get Token API ASE    login=${TOKEN_ID}    password=${PASSWORD}
#     &{headers}=    Create Dictionary    Authorization=Bearer ${token}

#     ${base_url}=    Set Variable    ${ENVIRONNEMENT}[${a_ENV}][ENDPOINT]
#     ${endpoint}=    Set Variable    /api/v1/csv-data/import/permissions
#     ${full_uri}=    Catenate    SEPARATOR=    ${base_url}    ${endpoint}

#     ${file_data}=    Get Binary File    ${chemin_fichier}
#     ${file_name}=    Get File Name    ${chemin_fichier}

#     &{files}=    Create Dictionary
#     @{file_tuple}=    Create List    ${file_name}    ${file_data}    text/csv
#     Set To Dictionary    ${files}    file    ${file_tuple}

#     &{data}=    Create Dictionary
#     ...    codeDepartement=${code_departement}
#     ...    type=RIGHTS_MATRIX

#     ${session_name}=    Set Variable    RIGHTS_MATRIX_UPLOAD_SESSION
#     IF    ${USE_PROXY} == ${TRUE}
#         Create Session    ${session_name}    ${base_url}    headers=&{headers}    proxies=&{PROXIES}    verify=True
#     ELSE
#         Create Session    ${session_name}    ${base_url}    headers=&{headers}    verify=True
#     END

#     ${response}=    POST On Session
#     ...    ${session_name}
#     ...    ${endpoint}
#     ...    files=&{files}
#     ...    data=&{data}
#     ...    expected_status=${expected_status}

#     Log    Upload réussi: ${response.json()}
#     RETURN    ${response}

# # =============================================================================
# # SECTION 3: VERIFICATION
# # =============================================================================

# Verifier Matrice Droits Tous Profils
#     [Documentation]    Vérifie la matrice pour tous les profils
#     [Arguments]    ${dictionnaire_matrice}

#     Log    🔍 Vérification de la matrice pour tous les profils

#     ${profils_testes}=    Set Variable    0
#     ${profils_reussis}=    Set Variable    0
#     ${permissions_totales_testees}=    Set Variable    0
#     ${permissions_totales_reussies}=    Set Variable    0

#     FOR    ${profil}    IN    @{PROFILS_UTILISATEUR}
#         ${profils_testes}=    Evaluate    ${profils_testes} + 1

#         TRY
#             ${permissions_testees}    ${permissions_reussies}=
#             ...    Verifier Profil Simple    ${profil}    ${dictionnaire_matrice}

#             ${permissions_totales_testees}=    Evaluate    ${permissions_totales_testees} + ${permissions_testees}
#             ${permissions_totales_reussies}=    Evaluate    ${permissions_totales_reussies} + ${permissions_reussies}
#             ${profils_reussis}=    Evaluate    ${profils_reussis} + 1

#             Log    ✅ Profil ${profil}: ${permissions_reussies}/${permissions_testees} permissions OK
#         EXCEPT    AS    ${error}
#             Log    ❌ Erreur pour le profil ${profil}: ${error}    level=WARN
#             Take Screenshot    erreur_profil_${profil}
#         END
#     END

#     Log    📊 RÉSUMÉ GLOBAL:
#     Log    📊 Profils testés: ${profils_reussis}/${profils_testes}
#     Log    📊 Permissions totales vérifiées: ${permissions_totales_reussies}/${permissions_totales_testees}

#     Valider Taux Reussite
#     ...    ${profils_reussis}
#     ...    ${profils_testes}
#     ...    ${permissions_totales_reussies}
#     ...    ${permissions_totales_testees}

# Verifier Tous Profils Avec Stats
#     [Documentation]    Vérifie tous les profils avec statistiques détaillées
#     [Arguments]    ${dictionnaire_matrice}

#     Log    🎯 === DÉBUT VÉRIFICATION AVEC WARNINGS DÉTAILLÉS ===    WARN

#     &{stats}=    Create Dictionary
#     ...    profils_total=0
#     ...    profils_ok=0
#     ...    profils_ko=0
#     ...    total_permissions=0
#     ...    total_reussies=0
#     ...    profils_problematiques=@{EMPTY}

#     @{profils_problematiques}=    Create List
#     ${profils_total}=    Get Length    ${PROFILS_UTILISATEUR}

#     FOR    ${profil}    IN    @{PROFILS_UTILISATEUR}
#         TRY
#             ${permissions_testees}    ${permissions_reussies}    ${echecs}=
#             ...    Verifier Profil Avec Details    ${profil}    ${dictionnaire_matrice}

#             Set To Dictionary    ${stats}    total_permissions    ${stats}[total_permissions] + ${permissions_testees}
#             Set To Dictionary    ${stats}    total_reussies    ${stats}[total_reussies] + ${permissions_reussies}

#             IF    ${echecs} == 0
#                 Set To Dictionary    ${stats}    profils_ok    ${stats}[profils_ok] + 1
#                 Log    ✅ Profil ${profil} - 100% réussite    WARN
#             ELSE
#                 Set To Dictionary    ${stats}    profils_ko    ${stats}[profils_ko] + 1
#                 Append To List    ${profils_problematiques}    ${profil}
#                 Log    🚨 Profil ${profil} - ${echecs} échecs sur ${permissions_testees}    WARN
#             END
#         EXCEPT    AS    ${error}
#             Set To Dictionary    ${stats}    profils_ko    ${stats}[profils_ko] + 1
#             Append To List    ${profils_problematiques}    ${profil}
#             Log    🚨 ERREUR CRITIQUE pour ${profil}: ${error}    ERROR
#         END
#     END

#     Set To Dictionary    ${stats}    profils_total    ${profils_total}
#     Set To Dictionary    ${stats}    profils_problematiques    ${profils_problematiques}

#     RETURN    ${stats}

# Verifier Profil Simple
#     [Documentation]    Vérification simple d'un profil
#     [Arguments]    ${profil}    ${dictionnaire_matrice}

#     ${matrice_attendue}=    Get From Dictionary    ${dictionnaire_matrice}    permissions_individuelles
#     ${permissions_groupees}=    Get From Dictionary    ${dictionnaire_matrice}    permissions_groupees
#     ${permissions_csv_presentes}=    Get From Dictionary    ${dictionnaire_matrice}    permissions_csv_presentes

#     ${profil_index}=    Get From Dictionary    ${MAPPING_PROFILS_HTML}    ${profil}
#     ${permissions_testees}=    Set Variable    0
#     ${permissions_reussies}=    Set Variable    0

#     # Vérifier permissions groupées
#     ${permissions_bases_keys}=    Get Dictionary Keys    ${permissions_groupees}
#     FOR    ${permission_base}    IN    @{permissions_bases_keys}
#         ${permission_base_existe_csv}=    Permission Base Existe Dans CSV
#         ...    ${permission_base}
#         ...    ${permissions_csv_presentes}

#         IF    ${permission_base_existe_csv}
#             ${permissions_testees}=    Evaluate    ${permissions_testees} + 1
#             ${types_droits}=    Get From Dictionary    ${permissions_groupees}    ${permission_base}

#             TRY
#                 Verifier Permission Combinee Simple
#                 ...    ${permission_base}
#                 ...    ${profil}
#                 ...    ${types_droits}
#                 ...    ${profil_index}
#                 ...    ${permissions_csv_presentes}
#                 ${permissions_reussies}=    Evaluate    ${permissions_reussies} + 1
#             EXCEPT
#                 Log    🚨 ${permission_base} ÉCHOUÉ pour ${profil}    WARN
#             END
#         END
#     END

#     # Vérifier permissions simples
#     ${permissions_simples}=    Get Dictionary Keys    ${matrice_attendue}
#     FOR    ${permission}    IN    @{permissions_simples}
#         ${permission_existe_csv}=    Run Keyword And Return Status
#         ...    Should Contain    ${permissions_csv_presentes}    ${permission}

#         IF    ${permission_existe_csv}
#             ${est_groupee}=    Permission Est Groupee    ${permission}    ${permissions_bases_keys}

#             IF    not ${est_groupee}
#                 ${permissions_testees}=    Evaluate    ${permissions_testees} + 1

#                 TRY
#                     Verifier Permission Simple    ${permission}    ${profil}    ${matrice_attendue}    ${profil_index}
#                     ${permissions_reussies}=    Evaluate    ${permissions_reussies} + 1
#                 EXCEPT
#                     Log    🚨 ${permission} ÉCHOUÉ pour ${profil}    WARN
#                 END
#             END
#         END
#     END

#     RETURN    ${permissions_testees}    ${permissions_reussies}

# Verifier Profil Avec Details
#     [Documentation]    Vérification détaillée d'un profil avec warnings
#     [Arguments]    ${profil}    ${dictionnaire_matrice}

#     Log    🔍 === DÉBUT VÉRIFICATION PROFIL: ${profil} ===    WARN

#     ${matrice_attendue}=    Get From Dictionary    ${dictionnaire_matrice}    permissions_individuelles
#     ${permissions_groupees}=    Get From Dictionary    ${dictionnaire_matrice}    permissions_groupees
#     ${permissions_csv_presentes}=    Get From Dictionary    ${dictionnaire_matrice}    permissions_csv_presentes

#     ${profil_index}=    Get From Dictionary    ${MAPPING_PROFILS_HTML}    ${profil}
#     ${permissions_testees}=    Set Variable    0
#     ${permissions_reussies}=    Set Variable    0
#     ${permissions_echouees}=    Set Variable    0

#     @{liste_echecs}=    Create List

#     # Traiter permissions groupées
#     ${permissions_bases_keys}=    Get Dictionary Keys    ${permissions_groupees}
#     FOR    ${permission_base}    IN    @{permissions_bases_keys}
#         ${permission_base_existe_csv}=    Permission Base Existe Dans CSV
#         ...    ${permission_base}
#         ...    ${permissions_csv_presentes}

#         IF    ${permission_base_existe_csv}
#             ${permissions_testees}=    Evaluate    ${permissions_testees} + 1
#             ${types_droits}=    Get From Dictionary    ${permissions_groupees}    ${permission_base}

#             TRY
#                 Verifier Permission Combinee Avec Warnings
#                 ...    ${permission_base}
#                 ...    ${profil}
#                 ...    ${types_droits}
#                 ...    ${profil_index}
#                 ...    ${permissions_csv_presentes}
#                 ${permissions_reussies}=    Evaluate    ${permissions_reussies} + 1
#                 Log    ✅ ${permission_base} OK pour ${profil}    DEBUG
#             EXCEPT    AS    ${error}
#                 ${permissions_echouees}=    Evaluate    ${permissions_echouees} + 1
#                 ${error_clean}=    Nettoyer Message Erreur    ${error}
#                 Append To List    ${liste_echecs}    ${permission_base}: ${error_clean}
#                 Log    🚨 ${permission_base} ÉCHOUÉ pour ${profil}: ${error_clean}    WARN
#             END
#         END
#     END

#     # Traiter permissions simples
#     ${permissions_simples}=    Get Dictionary Keys    ${matrice_attendue}
#     FOR    ${permission}    IN    @{permissions_simples}
#         ${permission_existe_csv}=    Run Keyword And Return Status
#         ...    Should Contain    ${permissions_csv_presentes}    ${permission}

#         IF    ${permission_existe_csv}
#             ${est_groupee}=    Permission Est Groupee    ${permission}    ${permissions_bases_keys}

#             IF    not ${est_groupee}
#                 ${permissions_testees}=    Evaluate    ${permissions_testees} + 1

#                 TRY
#                     Verifier Permission Simple Avec Warnings
#                     ...    ${permission}
#                     ...    ${profil}
#                     ...    ${matrice_attendue}
#                     ...    ${profil_index}
#                     ${permissions_reussies}=    Evaluate    ${permissions_reussies} + 1
#                     Log    ✅ ${permission} OK pour ${profil}    DEBUG
#                 EXCEPT    AS    ${error}
#                     ${permissions_echouees}=    Evaluate    ${permissions_echouees} + 1
#                     ${error_clean}=    Nettoyer Message Erreur    ${error}
#                     Append To List    ${liste_echecs}    ${permission}: ${error_clean}
#                     Log    🚨 ${permission} ÉCHOUÉ pour ${profil}: ${error_clean}    WARN
#                 END
#             END
#         END
#     END

#     Afficher Resume Profil
#     ...    ${profil}
#     ...    ${permissions_testees}
#     ...    ${permissions_reussies}
#     ...    ${permissions_echouees}
#     ...    ${liste_echecs}

#     RETURN    ${permissions_testees}    ${permissions_reussies}    ${permissions_echouees}

# # =============================================================================
# # SECTION 4: VERIFICATION DES PERMISSIONS
# # =============================================================================

# Verifier Permission Combinee Simple
#     [Documentation]    Vérifie une permission combinée (version simple)
#     [Arguments]
#     ...    ${permission_base}
#     ...    ${profil}
#     ...    ${types_droits}
#     ...    ${profil_index}
#     ...    ${permissions_csv_presentes}

#     ${ligne_permission}=    Trouver Ligne Permission Base    ${permission_base}    ${permissions_csv_presentes}
#     IF    $ligne_permission is None    RETURN

#     ${cellule_profil}=    Browser.Get Element    ${ligne_permission} >> td >> nth=${profil_index}
#     ${texte_cellule}=    Get Text    ${cellule_profil}
#     ${texte_propre}=    Strip String    ${texte_cellule}

#     ${droits_attendus}=    Analyser Droits Attendus    ${types_droits}    ${profil}
#     Verifier Coherence Droits    ${texte_propre}    ${droits_attendus}    ${permission_base}    ${profil}

# Verifier Permission Combinee Avec Warnings
#     [Documentation]    Vérifie une permission combinée avec warnings détaillés
#     [Arguments]
#     ...    ${permission_base}
#     ...    ${profil}
#     ...    ${types_droits}
#     ...    ${profil_index}
#     ...    ${permissions_csv_presentes}

#     ${ligne_permission}=    Trouver Ligne Permission Base    ${permission_base}    ${permissions_csv_presentes}
#     IF    $ligne_permission is None
#         Log    ⚠️ Permission ${permission_base} ignorée car non présente dans le tableau HTML    WARN
#         RETURN
#     END

#     ${cellule_profil}=    Browser.Get Element    ${ligne_permission} >> td >> nth=${profil_index}
#     ${texte_cellule}=    Get Text    ${cellule_profil}
#     ${texte_propre}=    Strip String    ${texte_cellule}

#     ${droits_attendus}=    Analyser Droits Attendus    ${types_droits}    ${profil}
#     Verifier Coherence Droits Avec Warnings
#     ...    ${texte_propre}
#     ...    ${droits_attendus}
#     ...    ${permission_base}
#     ...    ${profil}
#     ...    ${permissions_csv_presentes}

# Verifier Permission Simple
#     [Documentation]    Vérifie une permission simple
#     [Arguments]    ${permission}    ${profil}    ${matrice_attendue}    ${profil_index}

#     ${ligne_permission}=    Trouver Ligne Permission    ${permission}
#     IF    $ligne_permission is None    RETURN

#     ${cellule_profil}=    Browser.Get Element    ${ligne_permission} >> td >> nth=${profil_index}
#     ${droits_permission}=    Get From Dictionary    ${matrice_attendue}    ${permission}
#     ${droit_attendu}=    Get From Dictionary    ${droits_permission}    ${profil}

#     Verifier Droit Dans Cellule Simple    ${cellule_profil}    ${permission}    ${profil}    ${droit_attendu}

# Verifier Permission Simple Avec Warnings
#     [Documentation]    Vérifie une permission simple avec warnings
#     [Arguments]    ${permission}    ${profil}    ${matrice_attendue}    ${profil_index}

#     ${ligne_permission}=    Trouver Ligne Permission    ${permission}
#     IF    $ligne_permission is None
#         Log    ⚠️ Permission ${permission} ignorée pour ${profil} (n'existe pas dans le tableau)    WARN
#         RETURN
#     END

#     ${cellule_profil}=    Browser.Get Element    ${ligne_permission} >> td >> nth=${profil_index}
#     ${droits_permission}=    Get From Dictionary    ${matrice_attendue}    ${permission}
#     ${droit_attendu}=    Get From Dictionary    ${droits_permission}    ${profil}

#     Verifier Droit Dans Cellule Avec Warnings    ${cellule_profil}    ${permission}    ${profil}    ${droit_attendu}

# # =============================================================================
# # SECTION 5: HELPERS ET UTILITAIRES
# # =============================================================================

# Permission Base Existe Dans CSV
#     [Documentation]    Vérifie si une permission de base existe dans le CSV
#     [Arguments]    ${permission_base}    ${permissions_csv_presentes}

#     FOR    ${permission_csv}    IN    @{permissions_csv_presentes}
#         IF    '${permission_csv}'.startswith('${permission_base}_')
#             RETURN    ${True}
#         END
#     END
#     RETURN    ${False}

# Permission Est Groupee
#     [Documentation]    Vérifie si une permission fait partie des groupées
#     [Arguments]    ${permission}    ${permissions_bases_keys}

#     FOR    ${base}    IN    @{permissions_bases_keys}
#         IF    '${permission}'.startswith('${base}_')    RETURN    ${True}
#     END
#     RETURN    ${False}

# Analyser Droits Attendus
#     [Documentation]    Analyse les droits attendus selon le CSV
#     [Arguments]    ${types_droits}    ${profil}

#     &{droits}=    Create Dictionary    view=${False}    edit=${False}    delete=${False}

#     ${types_keys}=    Get Dictionary Keys    ${types_droits}
#     FOR    ${type_droit}    IN    @{types_keys}
#         ${droits_profil}=    Get From Dictionary    ${types_droits}    ${type_droit}
#         ${droit_pour_profil}=    Get From Dictionary    ${droits_profil}    ${profil}

#         IF    '${type_droit}' == 'VIEW' and ${droit_pour_profil}
#             Set To Dictionary    ${droits}    view    ${True}
#         ELSE IF    '${type_droit}' == 'EDIT' and ${droit_pour_profil}
#             Set To Dictionary    ${droits}    edit    ${True}
#         ELSE IF    '${type_droit}' == 'DELETE' and ${droit_pour_profil}
#             Set To Dictionary    ${droits}    delete    ${True}
#         END
#     END

#     RETURN    ${droits}

# Verifier Coherence Droits
#     [Documentation]    Vérifie la cohérence des droits (version simple)
#     [Arguments]    ${texte_propre}    ${droits_attendus}    ${permission_base}    ${profil}

#     ${a_des_droits}=    Evaluate    ${droits_attendus}[view] or ${droits_attendus}[edit] or ${droits_attendus}[delete]

#     IF    ${a_des_droits}
#         Should Not Be Equal    ${texte_propre}    NO RIGHT
#         ...    msg=${profil} devrait avoir des droits pour ${permission_base} mais affiche: ${texte_propre}
#     ELSE
#         Should Be Equal    ${texte_propre}    NO RIGHT
#         ...    msg=${profil} ne devrait avoir aucun droit pour ${permission_base} mais affiche: ${texte_propre}
#     END

# Verifier Coherence Droits Avec Warnings
#     [Documentation]    Vérifie la cohérence des droits avec warnings détaillés
#     [Arguments]
#     ...    ${texte_propre}
#     ...    ${droits_attendus}
#     ...    ${permission_base}
#     ...    ${profil}
#     ...    ${permissions_csv_presentes}

#     ${a_des_droits}=    Evaluate    ${droits_attendus}[view] or ${droits_attendus}[edit] or ${droits_attendus}[delete]

#     IF    ${a_des_droits}
#         IF    '${texte_propre}' == 'NO RIGHT'
#             Log    🚨 WARNING: ${permission_base}\\[${profil}\\] - CSV a des droits mais Interface=NO RIGHT    WARN
#             Log
#             ...    🚨 Détail droits CSV: VIEW=${droits_attendus}[view], EDIT=${droits_attendus}[edit], DELETE=${droits_attendus}[delete]
#             ...    WARN
#             Fail
#             ...    INCOHÉRENCE: ${profil} devrait avoir des droits pour ${permission_base} mais affiche: ${texte_propre}
#         ELSE
#             Log    ✅ ${permission_base}\\[${profil}\\] - A des droits comme attendu: "${texte_propre}"    DEBUG
#         END

#         Verifier Droits Specifiques Avec Warnings
#         ...    ${texte_propre}
#         ...    ${droits_attendus}
#         ...    ${permission_base}
#         ...    ${profil}
#         ...    ${permissions_csv_presentes}
#     ELSE
#         IF    '${texte_propre}' != 'NO RIGHT'
#             Log
#             ...    🚨 WARNING: ${permission_base}\\[${profil}\\] - CSV=AUCUN DROIT mais Interface="${texte_propre}"
#             ...    WARN
#             Fail
#             ...    INCOHÉRENCE: ${profil} ne devrait avoir aucun droit pour ${permission_base} mais affiche: ${texte_propre}
#         ELSE
#             Log    ✅ ${permission_base}\\[${profil}\\] - Aucun droit comme attendu    DEBUG
#         END
#     END

# Verifier Droits Specifiques Avec Warnings
#     [Documentation]    Vérifie les droits spécifiques avec warnings
#     [Arguments]
#     ...    ${texte_propre}
#     ...    ${droits_attendus}
#     ...    ${permission_base}
#     ...    ${profil}
#     ...    ${permissions_csv_presentes}

#     IF    ${droits_attendus}[view]
#         ${view_existe_csv}=    Run Keyword And Return Status
#         ...    Should Contain    ${permissions_csv_presentes}    ${permission_base}_VIEW
#         IF    ${view_existe_csv}
#             IF    not 'VIEW' in '${texte_propre}'
#                 Log
#                 ...    🚨 WARNING: ${permission_base}\\[${profil}\\] - CSV a VIEW mais pas dans Interface="${texte_propre}"
#                 ...    WARN
#                 Fail
#                 ...    INCOHÉRENCE VIEW: ${profil} devrait avoir VIEW pour ${permission_base} (affiché: ${texte_propre})
#             END
#         END
#     END

#     IF    ${droits_attendus}[edit]
#         ${edit_existe_csv}=    Run Keyword And Return Status
#         ...    Should Contain    ${permissions_csv_presentes}    ${permission_base}_EDIT
#         IF    ${edit_existe_csv}
#             IF    not 'EDIT' in '${texte_propre}'
#                 Log
#                 ...    🚨 WARNING: ${permission_base}\\[${profil}\\] - CSV a EDIT mais pas dans Interface="${texte_propre}"
#                 ...    WARN
#                 Fail
#                 ...    INCOHÉRENCE EDIT: ${profil} devrait avoir EDIT pour ${permission_base} (affiché: ${texte_propre})
#             END
#         END
#     END

#     IF    ${droits_attendus}[delete]
#         ${delete_existe_csv}=    Run Keyword And Return Status
#         ...    Should Contain    ${permissions_csv_presentes}    ${permission_base}_DELETE
#         IF    ${delete_existe_csv}
#             IF    not 'DELETE' in '${texte_propre}'
#                 Log
#                 ...    🚨 WARNING: ${permission_base}\\[${profil}\\] - CSV a DELETE mais pas dans Interface="${texte_propre}"
#                 ...    WARN
#                 Fail
#                 ...    INCOHÉRENCE DELETE: ${profil} devrait avoir DELETE pour ${permission_base} (affiché: ${texte_propre})
#             END
#         END
#     END

# Verifier Droit Dans Cellule Simple
#     [Documentation]    Vérifie le droit dans une cellule (version simple)
#     [Arguments]    ${element_cellule}    ${permission}    ${profil}    ${droit_attendu}

#     ${texte_cellule}=    Get Text    ${element_cellule}
#     ${texte_propre}=    Strip String    ${texte_cellule}

#     IF    $droit_attendu is True
#         Should Not Be Equal    ${texte_propre}    NO RIGHT
#         ...    msg=Le profil ${profil} devrait avoir le droit ${permission} (affiché: ${texte_propre})
#     ELSE
#         Should Be Equal    ${texte_propre}    NO RIGHT
#         ...    msg=Le profil ${profil} ne devrait pas avoir le droit ${permission} (affiché: ${texte_propre})
#     END

# Verifier Droit Dans Cellule Avec Warnings
#     [Documentation]    Vérifie le droit dans une cellule avec warnings
#     [Arguments]    ${element_cellule}    ${permission}    ${profil}    ${droit_attendu}

#     ${texte_cellule}=    Get Text    ${element_cellule}
#     ${texte_propre}=    Strip String    ${texte_cellule}
#     Log    Permission ${permission} pour ${profil}: attendu=${droit_attendu}, affiché="${texte_propre}"    DEBUG

#     IF    $droit_attendu is True
#         IF    '${texte_propre}' == 'NO RIGHT'
#             Log    🚨 WARNING: ${permission}\\[${profil}\\] - CSV=OUI mais Interface=NO RIGHT    WARN
#             Fail    INCOHÉRENCE: ${profil} devrait avoir le droit ${permission} (CSV=1) mais affiche "NO RIGHT"
#         ELSE
#             Log    ✅ ${permission}\\[${profil}\\] - CSV=OUI, Interface="${texte_propre}" ✓    DEBUG
#         END
#     ELSE
#         IF    '${texte_propre}' != 'NO RIGHT'
#             Log    🚨 WARNING: ${permission}\\[${profil}\\] - CSV=NON mais Interface="${texte_propre}"    WARN
#             Fail
#             ...    INCOHÉRENCE: ${profil} ne devrait pas avoir le droit ${permission} (CSV=0) mais affiche "${texte_propre}"
#         ELSE
#             Log    ✅ ${permission}\\[${profil}\\] - CSV=NON, Interface=NO RIGHT ✓    DEBUG
#         END
#     END

# Nettoyer Message Erreur
#     [Documentation]    Nettoie les messages d'erreur en échappant les crochets
#     [Arguments]    ${error}

#     ${error_clean}=    Replace String    ${error}    [    \\[
#     ${error_clean}=    Replace String    ${error_clean}    ]    \\]
#     RETURN    ${error_clean}

# # =============================================================================
# # SECTION 6: RECHERCHE ET NAVIGATION
# # =============================================================================

# Trouver Ligne Permission
#     [Documentation]    Trouve une ligne de permission spécifique dans le tableau HTML
#     [Arguments]    ${permission}

#     TRY
#         ${ligne}=    Browser.Get Element    xpath=//tr[td[1]//p[normalize-space()='${permission}']]
#         Log    ✓ Permission ${permission} trouvée dans HTML
#         RETURN    ${ligne}
#     EXCEPT
#         Log    ✗ Permission ${permission} non trouvée dans HTML    DEBUG
#         RETURN    ${None}
#     END

# Trouver Ligne Permission Base
#     [Documentation]    Trouve la ligne contenant une permission de base dans le tableau HTML
#     [Arguments]    ${permission_base}    ${permissions_csv_presentes}

#     @{variantes_reelles_csv}=    Create List
#     @{variantes_possibles}=    Create List    VIEW    EDIT    DELETE

#     FOR    ${type_droit}    IN    @{variantes_possibles}
#         ${variante_complete}=    Set Variable    ${permission_base}_${type_droit}
#         ${existe_dans_csv}=    Run Keyword And Return Status
#         ...    Should Contain    ${permissions_csv_presentes}    ${variante_complete}

#         IF    ${existe_dans_csv}
#             Append To List    ${variantes_reelles_csv}    ${variante_complete}
#         END
#     END

#     ${nb_variantes}=    Get Length    ${variantes_reelles_csv}
#     IF    ${nb_variantes} == 0
#         ${permission_base_existe}=    Run Keyword And Return Status
#         ...    Should Contain    ${permissions_csv_presentes}    ${permission_base}

#         IF    ${permission_base_existe}
#             Append To List    ${variantes_reelles_csv}    ${permission_base}
#         ELSE
#             Log    ❌ Aucune variante de ${permission_base} trouvée dans CSV    level=WARN
#             RETURN    ${None}
#         END
#     END

#     FOR    ${variante_csv}    IN    @{variantes_reelles_csv}
#         TRY
#             ${ligne}=    Browser.Get Element    xpath=//tr[td[1]//p[normalize-space()='${variante_csv}']]
#             Log    ✅ Permission ${permission_base} trouvée dans HTML via variante ${variante_csv}
#             RETURN    ${ligne}
#         EXCEPT
#             CONTINUE
#         END
#     END

#     Log    ❌ Permission ${permission_base} non trouvée dans le tableau HTML    level=WARN
#     RETURN    ${None}

# Naviguer Vers Page Droits
#     [Documentation]    Navigue vers la page de gestion des droits

#     ${menu_droits_visible}=    Run Keyword And Return Status
#     ...    Wait For Elements State    text=Administration    visible    timeout=2s

#     IF    ${menu_droits_visible}
#         Go To    https://dev.lefil.lamanufacture-dcdc.fr/#/admin/permissions
#         Wait For Elements State    //select[@id='purposeId']    visible    timeout=10s
#         Wait For Elements State    //select[@id='purposeId']    enabled    timeout=10s
#         Click    //select[@id='purposeId']
#         Select Options By    //select[@id='purposeId']    text    88 - Vosges
#     ELSE
#         Log    Menu Droits non accessible pour ce profil    level=WARN
#         Fail    Page Droits non accessible
#     END

# # =============================================================================
# # SECTION 7: AFFICHAGE ET STATISTIQUES
# # =============================================================================

# Afficher Resume Profil
#     [Documentation]    Affiche le résumé pour un profil
#     [Arguments]
#     ...    ${profil}
#     ...    ${permissions_testees}
#     ...    ${permissions_reussies}
#     ...    ${permissions_echouees}
#     ...    ${liste_echecs}

#     Log    📊 === RÉSUMÉ PROFIL ${profil} ===    WARN
#     Log    📊 Permissions testées: ${permissions_testees}    WARN
#     Log    📊 Permissions réussies: ${permissions_reussies}    WARN
#     Log    📊 Permissions échouées: ${permissions_echouees}    WARN

#     ${taux_reussite}=    Evaluate
#     ...    ${permissions_reussies} / ${permissions_testees} * 100 if ${permissions_testees} > 0 else 0
#     ${taux_reussite_formate}=    Evaluate    round(${taux_reussite}, 1)
#     Log    📈 Taux de réussite: ${taux_reussite_formate}%    WARN

#     IF    ${permissions_echouees} > 0
#         Log    🚨 === ÉCHECS DÉTAILLÉS POUR ${profil} ===    ERROR
#         FOR    ${echec}    IN    @{liste_echecs}
#             Log    🔸 ${echec}    ERROR
#         END

#         IF    ${taux_reussite} < 80
#             Log    ⚠️ ATTENTION: Taux d'échec élevé pour ${profil} (${taux_reussite_formate}%)    WARN
#         END
#     ELSE
#         Log    🎉 PARFAIT: Aucun échec pour ${profil}!    WARN
#     END

# Afficher Bilan Final
#     [Documentation]    Affiche le bilan final avec statistiques
#     [Arguments]    ${stats}

#     Log    🎯 === BILAN FINAL GLOBAL ===    WARN
#     Log    📊 PROFILS TOTAUX: ${stats}[profils_total]    WARN
#     Log    ✅ PROFILS OK: ${stats}[profils_ok]    WARN
#     Log    ❌ PROFILS KO: ${stats}[profils_ko]    WARN
#     Log    📊 PERMISSIONS TOTALES: ${stats}[total_permissions]    WARN
#     Log    ✅ PERMISSIONS RÉUSSIES: ${stats}[total_reussies]    WARN

#     ${taux_global}=    Evaluate
#     ...    ${stats}[total_reussies] / ${stats}[total_permissions] * 100 if ${stats}[total_permissions] > 0 else 0
#     ${taux_global_formate}=    Evaluate    round(${taux_global}, 1)
#     Log    📈 TAUX DE RÉUSSITE GLOBAL: ${taux_global_formate}%    WARN

#     IF    ${taux_global} >= 95
#         Log    🎉 EXCELLENT! Quasi perfection!    WARN
#     ELSE IF    ${taux_global} >= 80
#         Log    ✅ BON: Taux acceptable    WARN
#     ELSE IF    ${taux_global} >= 60
#         Log    ⚠️ MOYEN: Améliorations nécessaires    WARN
#     ELSE
#         Log    🚨 CRITIQUE: Beaucoup de problèmes détectés!    ERROR
#     END

#     IF    ${stats}[profils_ko] > 0
#         Log    🚨 === PROFILS AVEC PROBLÈMES ===    ERROR
#         FOR    ${profil_pb}    IN    @{stats}[profils_problematiques]
#             Log    🔸 ${profil_pb}    ERROR
#         END
#     END

# Valider Taux Reussite
#     [Documentation]    Valide les taux de réussite finaux
#     [Arguments]
#     ...    ${profils_reussis}
#     ...    ${profils_testes}
#     ...    ${permissions_totales_reussies}
#     ...    ${permissions_totales_testees}

#     ${taux_reussite_profils}=    Evaluate    ${profils_reussis} / ${profils_testes} if ${profils_testes} > 0 else 0
#     ${taux_reussite_permissions}=    Evaluate
#     ...    ${permissions_totales_reussies} / ${permissions_totales_testees} if ${permissions_totales_testees} > 0 else 0

#     Should Be True    ${taux_reussite_profils} >= 0.8
#     ...    msg=Trop d'échecs sur les profils: ${profils_reussis}/${profils_testes} (${taux_reussite_profils})

#     Should Be True
#     ...    ${taux_reussite_permissions} >= 0.8
#     ...    msg=Trop d'échecs sur les permissions: ${permissions_totales_reussies}/${permissions_totales_testees} (${taux_reussite_permissions})
