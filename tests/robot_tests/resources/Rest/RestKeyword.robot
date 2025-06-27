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
Resource    ../../DATA/ihm_sc2.robot
Library     RequestsLibrary


*** Variables ***
# Fichiers CSV originaux (NE JAMAIS MODIFIER)
${CSV_DIR}      ${CURDIR}/Csv_File
${a_ENV}        Dev    # True / False
${BROWSER}      chromium    # chromium / ie


*** Keywords ***
Get File Name
    [Arguments]    ${path}
    ${parts}=    Split String    ${path}    ${/}
    ${parts2}=    Split String    ${path}    \\
    ${nb1}=    Get Length    ${parts}
    ${nb2}=    Get Length    ${parts2}
    ${parts}=    Set Variable If    ${nb2} > ${nb1}    ${parts2}    ${parts}
    ${filename}=    Get From List    ${parts}    -1
    RETURN    ${filename}

Get Token API ASE
    [Arguments]    ${login}    ${password}
    &{headers}=    Create Dictionary    Content-Type=application/x-www-form-urlencoded
    IF    ${USE_PROXY} == ${TRUE}
        # ${proxy_server}=    Fetch From Right    ${PROXY3}    /
        # &{PROXIES}=    Create Dictionary    http=${proxy_server}    https=${proxy_server}
        Create Session
        ...    API_V2_SESSION
        ...    ${ENVIRONNEMENT}[${a_ENV}][KEYCLOAK]
        ...    headers=&{headers}
        ...    proxies=&{PROXIES}
        ...    verify=True
    ELSE
        Create Session
        ...    API_V2_SESSION
        ...    ${ENVIRONNEMENT}[${a_ENV}][KEYCLOAK]
        ...    headers=&{headers}
        ...    verify=True
    END
    ${body}=    Create Dictionary
    ...    client_id=${login}
    ...    client_secret=${password}
    ...    scope=email
    ...    grant_type=client_credentials
    ${response}=    POST On Session    API_V2_SESSION    /token    data=${body}
    Log    ${response.text}
    ${json_response}=    Convert String To Json    ${response.text}
    ${token}=    Set Variable    ${json_response['access_token']}
    Log    ${token}
    RETURN    ${token}

Upload Zip File
    [Arguments]    ${token}    ${file_path}    ${expected_status}=200
    &{headers}=    Create Dictionary    Authorization=Bearer ${token}

    # Définir les URLs de base (à adapter selon votre configuration)
    ${base_url}=    Set Variable   ${ENVIRONNEMENT}[${a_ENV}][ENDPOINT]
    ${endpoint}=    Set Variable    ${POSTENDPOINT}[ENDPOINT][csv-zip]
    ${full_uri}=    Catenate    SEPARATOR=    ${base_url}    ${endpoint}
    Log    Full URI: ${full_uri}

    ${file-data}=    OperatingSystem.Get Binary File    ${file_path}
    &{files}=    Create Dictionary    file=${file-data}

    IF    ${USE_PROXY} == ${TRUE}
        Log    🌐 Configuration avec proxy HTTP
        # Utiliser HTTP pour les proxies, même pour les requêtes HTTPS
        Create Session
        ...    FILE_UPLOAD_SESSION
        ...    ${base_url}
        ...    headers=&{headers}
        ...    proxies=&{PROXIES}
        ...    verify=True
    ELSE
        Log    🔗 Configuration sans proxy (connexion directe)
        Create Session
        ...    FILE_UPLOAD_SESSION
        ...    ${base_url}
        ...    headers=&{headers}
        ...    verify=True
    END

    ${response}=    POST On Session
    ...    FILE_UPLOAD_SESSION
    ...    ${endpoint}
    ...    files=&{files}
    ...    expected_status=${expected_status}

    Log    Response: ${response.text}
    RETURN    ${response}

Test Delete All By Department
    ${token}=    Get Token API ASE    login=${TOKEN_ID}    password=${PASSWORD}
    ${response}=    Simple POST Request
    ...    ${ENVIRONNEMENT}[${a_ENV}][ENDPOINT]/api/v1/test/user/delete-all-by-department?department=${DEPARTEMENT}
    ...    ${token}
    ...    expected_status=200

Simple POST Request
    [Documentation]    Performs a simple POST request to the given full URI with token authentication
    [Arguments]    ${full_uri}    ${token}    ${body}=None    ${expected_status}=200

    &{headers}=    Create Dictionary    Authorization=Bearer ${token}    Content-Type=application/json

    # Create session without having to worry about base URLs
    Create Session    SIMPLE_POST_SESSION    ${full_uri}    headers=&{headers}    verify=True    proxies=&{proxies}

    # Log request details
    Log    Making POST request to: ${full_uri}

    IF    ${USE_PROXY} == ${TRUE}
        Log    🌐 Configuration avec proxy HTTP
        # Utiliser HTTP pour les proxies, même pour les requêtes HTTPS
        Create Session
        ...    SIMPLE_POST_SESSION
        ...    ${full_uri}
        ...    headers=&{headers}
        ...    verify=True
        ...    proxies=&{PROXIES}
    END

    # Make the request - Modification: utiliser une chaîne vide au lieu de "/"
    ${response}=    POST On Session
    ...    SIMPLE_POST_SESSION
    ...    url=    # URL vide pour ne pas ajouter de slash supplémentaire
    ...    json=${body}
    ...    expected_status=${expected_status}

    Log    Response status: ${response.status_code}
    Log    Response body: ${response.text}

    RETURN    ${response}
