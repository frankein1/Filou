*** Settings ***
Documentation     Common Keywords transverses
Library           Collections
Library           DateTime
Library           OperatingSystem
Library           Process
Library           String
Library           XML
Library           JSONLibrary
Library           base64
Variables         global_variables.py

*** Keywords ***
Set Proxy Settings
    [Arguments]    ${type_test}
    [Documentation]    Paramétrage du proxy selon le type de test à exécuter (ihm, rest, soap)
    IF    '${type_test}' == 'rest'
        IF    ${PROXY} == True
            &{proxy_dict}    Create Dictionary    http=${PROXIES}[PROXIY_HTTP]    https=${PROXIES}[PROXIY_HTTPS]
            RETURN    ${proxy_dict}
        ELSE
            RETURN    ${None}
        END
    ELSE IF    '${type_test}' == 'soap'
        IF    ${PROXY} == True    Set Proxies    http    ${PROXIES}[PROXIY_HTTP]    https    ${PROXIES}[PROXIY_HTTP]
    ELSE IF    '${type_test}' == 'ihm'
        ${proxy_server}    Set Variable If    ${PROXY} == True    {'server': '{proxy_dict}'}    ${None}
        RETURN    ${proxy_server}
    ELSE
        Fail    type de test '${type_test}' non reconnu pour paramétrer le proxy (choix : rest, soap, ihm)
    END

Decode Base64
    [Arguments]    ${B64}    ${expected_remat_filepath}
    [Documentation]    Decodage d'une base64 et rematérialisation du fichier correspondant
    # Décodage
    ${bytes}    Standard B64decode    ${B64}
    # Rematerialisation
    Create Binary File    ${expected_remat_filepath}    ${bytes}
