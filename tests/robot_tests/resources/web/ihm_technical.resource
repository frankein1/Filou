*** Settings ***
Library           DateTime
Library           OperatingSystem
Library           Browser    run_on_failure=ScreenShotFailure    enable_presenter_mode=${False}
Variables         ../common/global_variables.py
Variables         locators.py
Resource          ../common/common.resource

*** Variables ***
${BROWSER_PRES}    False    # True : Mode presentation, False : Mode Normal
&{Presenter_Mode}    duration=3 seconds    width=5px    style=dotted    color=red    # Param IMPORT Mode Presentation : enable_presenter_mode
${ROOT_PATH}      ${CURDIR}${/}..${/}..${/}
${DEBUG}          False    # True stockage des fichiers captures / False capture seuelemtndans la log
${HEADLESS}       False
${MODE}           0s    # 0s pour mode normal
${BROWSER}        chromium    # chromium, firefox, webkit
${DEPARTEMENT}   88
${EMAIL_PREFIX}  test_ase
${PASSWORD}      HldgeeAmRmGo0r9EtSqmCLrCLSDcR6lN
${TOKEN_ID}      dep_88_robot
${USE_PROXY}     ${False}    # True pour utiliser un proxy, False pour ne pas en utiliser
${DELETE_DEPARTMENT}       ${True}
${CREATE_USER_ACCOUNTS}      ${True}

*** Keywords ***
IHM Suite SetUp
    [Arguments]    ${ENV}    ${HEADLESS}    ${set_db_connexion}=${False}    ${recording}=${False}
    [Documentation]    Set up executé avant toute exécution de test case. Il comprend :
    ...    - connexion a la base de données
    ...    - parametrage des settings du browser : choix du browser, headless mode, recording, downloads folder, proxy, timeout
    ...    - ouverture et navigation vers une url
    ...    | *Arguments* | *Type* | *Description* | *Default Value* |
    ...    | ENV | str | environnement de test renvoyant vers l'url correspondante | |
    ...    | HEADLESS | bool | True(sans interface)/False(affichage du navigateur) | |
    ...    | db_connexion | bool | set to True pour initier une connexion a la BDD de l'environnement choisi | False |
    ...    | recording | bool | set to True pour enregistrer l'exécution du(es) test(s) joué(s)| False |
    Comment    IMPORT : Param : enable_presenter_mode avec liste pour passer en mode presentation \ : ${Presenter_Mode} sinon enable_presenter_mode=${False}
    Comment    enable_presenter_mode={"duration": "3 seconds", "width": "4px", "style": "dotted", "color": "red"}
    Log Many    ${ENV}    ${HEADLESS}    ${set_db_connexion}
    # Connexion a la BDD (False par defaut)
    Comment    DB Connexion NEW    ${set_db_connexion}
    # Parametrage du recording du test (False par defaut)
    ${record_settings}    Set Variable If    ${recording}    ${RECORD_MODE}    ${None}
    ${DirVideo}    Join Path    ${ROOT_PATH}${/}data${/}web${/}videos
    ${DirVideo}    Normalize Path    ${DirVideo}
    Set To Dictionary    ${RECORD_MODE}    dir=${DirVideo}
    # Paramétrage du proxy
    ${proxy_settings}    Set Proxy Settings    ihm
    # Demarrage d'un browser process
    ${DOWNLOADS_PATH}    Join Path    ${ROOT_PATH}${/}data${/}web${/}downloads
    ${DOWNLOADS_PATH}    Normalize Path    ${DOWNLOADS_PATH}
    New Browser    ${BROWSER}    headless=${HEADLESS}    timeout=15s    downloadsPath=${DOWNLOADS_PATH}    proxy=${proxy_settings}    slowMo=${MODE}
    # Creation d'un contexte partagé par les tests de la suite
    IF    '${BROWSER_PRES}' == 'True'
        &{Mode_Setting}    Create Dictionary    width    ${BROWSER_MODE}[Pres_Mode][width]    height    ${BROWSER_MODE}[Pres_Mode][height]
    ELSE
        &{Mode_Setting}    Create Dictionary    width    ${BROWSER_MODE}[Normal_Mode][width]    height    ${BROWSER_MODE}[Normal_Mode][height]
    END
    New Context    ignoreHTTPSErrors=True    viewport=${Mode_Setting}    acceptDownloads=${True}    recordVideo=${record_settings}
    # Parametrage du timeout par defaut
    Set Browser Timeout    15s
    Set Assertion Formatters    {"Get Text": ["strip", "normalize spaces"]}
    # Chargement de l'url dans une nouvelle page (tab)
    New Page    ${ENVIRONNEMENT}[${ENV}][URL]

# IHM Test SetUp
#     [Arguments]    ${ENV}    ${APASESSIONID_cookie}=${None}
#     [Documentation]    Set up executé au debut de chaque test case. Il comprend :
#     ...    - Ouverture d'une nouvelle page(browser tab)
#     ...    - Navigation vers la page de connexion Keycloak
#     WHILE    ${True}    limit=2    on_limit_message=Affichage page de login KO : ${ENV}
#         New Page    ${ENVIRONNEMENT}[${ENV}][URL]
#         IF    '${BROWSER_PRES}' == 'True'
#             Comment    Temps necessaire pour agarndir la fenetre pour eviter un plantage
#             Sleep    3s
#         END
#         ${KC_status}    Run Keyword And Return Status    Wait For Elements State    ${page_keycloak_locators}[elements][KC_login_locator]    visible
#         IF    $KC_status == ${False}
#             Run Keyword IF    '${BROWSER_PRES}' == 'False'    Take Screenshot
#             # SessionStorage Clear
#             Close Page
#         ELSE
#             BREAK
#         END
#     END

IHM Test SetUp
    [Arguments]    ${ENV}    ${APASESSIONID_cookie}=${None}
    [Documentation]    Set up executé au debut de chaque test case. Il comprend :
    ...    - Navigation vers la page de connexion Keycloak
    WHILE    ${True}    limit=2    on_limit_message=Affichage page de login KO : ${ENV}
        # Remplacer New Page par Go To pour réutiliser l'onglet existant
        Go To    ${ENVIRONNEMENT}[${ENV}][URL]
        IF    '${BROWSER_PRES}' == 'True'
            Comment    Temps necessaire pour agarndir la fenetre pour eviter un plantage
            Sleep    3s
        END
        ${KC_status}    Run Keyword And Return Status    Wait For Elements State    ${page_keycloak_locators}[elements][KC_login_locator]    visible
        # Handle CGU Validation Modal
        IF    $KC_status == ${False}
            Run Keyword IF    '${BROWSER_PRES}' == 'False'    Take Screenshot
            # Pas besoin de fermer la page, juste réessayer
        ELSE
            BREAK
        END
    END

# KC Login
#     [Arguments]    ${List}
#     [Documentation]    Connexion page d'authentification Keycloak
#     ...    - {List} : Contient les informations de connexion (user / password)
#     Comment    Connexion
#     ${error_status}    Set Variable    ${True}
#     WHILE    '${error_status}' == '${True}'    limit=2    on_limit_message=Affichage page d'accueil KO (pb d'authentification KC)
#         Type Text    ${page_keycloak_locators}[elements][KC_login_locator]    ${List}[login]
#         Type Text    ${page_keycloak_locators}[elements][KC_password_locator]    ${List}[password]
#         Run Keyword IF    '${BROWSER_PRES}' == 'False'    Take Screenshot
#         Click    ${page_keycloak_locators}[elements][KC_connexion_locator]
#         ${error_status}    ErreurConnexionKC    ${List}[login]
#         IF    $error_status == ${True}    CONTINUE
#     END

KC Login
    [Arguments]    ${List}
    [Documentation]    Connexion page d'authentification Keycloak
    ...    - {List} : Contient les informations de connexion (user / password)
    Comment    Connexion
    ${error_status}    Set Variable    ${True}
    ${login_attempts}    Set Variable    0
    WHILE    '${error_status}' == '${True}'    limit=3    on_limit_message=Échec de connexion après plusieurs tentatives
        ${login_attempts}    Evaluate    ${login_attempts} + 1
        
        Type Text    ${page_keycloak_locators}[elements][KC_login_locator]    ${List}[login]
        Type Text    ${page_keycloak_locators}[elements][KC_password_locator]    ${List}[password]
        Run Keyword IF    '${BROWSER_PRES}' == 'False'    Take Screenshot
        Click    ${page_keycloak_locators}[elements][KC_connexion_locator]

        Log To Console  message="Connexion en cours, tentative ${login_attempts} pour l'utilisateur ${List}[login]"

        Sleep    2s
        Handle CGU Validation Modal
        
        # Vérifier si le message de timeout est présent après la tentative de connexion
        ${timeout_exists}    Browser.Get Element Count    xpath=//div[contains(@class, 'MuiAlert-colorError')]//p[contains(text(), "Le temps imparti pour la connexion est écoulé")]
        
        IF    ${timeout_exists} > 0
            Log    Message de timeout détecté, rechargement de la page et nouvelle tentative (tentative ${login_attempts})
            Browser.Reload
            CONTINUE
        END
        
        # Vérifier les autres erreurs de connexion
        ${error_status}    ErreurConnexionKC    ${List}[login]
        IF    $error_status == ${True}    CONTINUE
    END

Quitter
    [Documentation]    Se déconnecter d'un espace enfant
    Comment    Verif si menu burguer
    ${is_displayed}    Run Keyword And Return Status    Wait For Elements State    ${menu_burger}[elements][open]    state=visible    timeout=2 s
    Comment    Afficher le menu si present
    IF    ${is_displayed}    Click    ${menu_burger}[elements][open]
    Comment    Quitter l espace enfant
    Click    ${menu_burger}[elements][quitter]

Deconnecter
    [Documentation]    Se déconnecter
    Comment    Verif si menu burguer    Get Element
    ${is_displayed}    Run Keyword And Return Status    Wait For Elements State    ${menu_burger}[elements][open]    state=visible    timeout=2 s
    Comment    Afficher le menu si present
    IF    ${is_displayed}    Click    ${menu_burger}[elements][open]
    Comment    Se deconnecter
    Click    ${menu_burger}[elements][logout]

ScreenShotFailure
    [Documentation]    Gestion du stckage des fichiers de captures d'écran en cas d'erreur
    Take Screenshot
    IF    '${DEBUG}' == 'True'
        ${path}    Join Path    ${ROOT_PATH}${/}browser${/}screenshot
        ${path}    Normalize Path    ${path}
        ${random}    Evaluate    random.randint(0, sys.maxsize)
        Take Screenshot    filename=${path}${/}Screen_${random}
    END

ErreurConnexionKC
    [Arguments]    ${Profil}
    [Documentation]    Gestion des erreurs de connexion
    Log    Erreur de connexion \ ${a_ENV} , ${Profil}

IHM Test Teardown
    [Arguments]    ${new_ihm}=${True}
    [Documentation]    TearDown executé à la fin de chaque test case quel que soit son statut
    Comment    Se Deconnecter    ${new_ihm}
    Deconnecter
    # Deconnecter

Wait For Page To Be Loaded
    [Arguments]    ${legacy}=${False}
    [Documentation]    Attend la disparition du spinner de chargement de la page (si le spinner apparait)
    ${spinner_locator}    Set Variable If    ${legacy}    ${spinner}[legacy]    ${spinner}[angular]
    ${spinner_status}    Run Keyword And Return Status    Wait For Elements State    ${spinner_locator}    visible    timeout=3s
    IF    ${spinner_status}    Wait For Elements State    ${spinner_locator}    hidden    timeout=60s


Handle CGU Validation Modal
    [Documentation]    Ferme la popup de début de connexion si elle est présente

    ${popup_visible}=    Run Keyword And Return Status
    ...    Wait For Elements State
    ...    id=modalBody
    ...    visible
    ...    timeout=5s

    IF    ${popup_visible}    
        Click    id=label-select-all
        Wait For Elements State   xpath=//button[contains(text(), ' Valider ')]    enabled    timeout=10s
        # Cliquer sur le bouton Valider
        Click    xpath=//button[contains(text(), ' Valider ')]
                
        # Attendre que la modal disparaisse
        Wait For Elements State    id=modalBody    detached    timeout=10s
                
        Log    CGU modal handled successfully
    ELSE
        Log    CGU modal not present, continuing
    END

Click Create Account By Child Name
    [Documentation]    Cherche la carte de l'enfant par son nom et clique sur "Créer le compte"
    [Arguments]    ${child_name}    ${email}
    # Trouver directement le bouton "Créer le compte" associé à l'enfant
    Wait For Elements State
    ...    //div[@id='child-name' and contains(text(), '${child_name}')]/ancestor::div[contains(@class, "card")]//button[contains(@id, 'createUserModal-')]
    ...    visible
    ...    timeout=10s
    Click
    ...    //div[@id='child-name' and contains(text(), '${child_name}')]/ancestor::div[contains(@class, "card")]//button[contains(@id, 'createUserModal-')]
    Handle Create User Modal    ${email}

Handle Create User Modal
    [Documentation]    Remplit et valide le formulaire de création de compte utilisateur
    [Arguments]    ${email}
    # Attendre que la modale soit visible
    Wait For Elements State    xpath=//app-create-user-modal    visible    timeout=5s
    # Vérifier que c'est bien la bonne modale (optionnel)
    ${modal_title}    Get Text    xpath=//div[@id='modalIcon' and contains(@class, 'titre-model')]
    Log    Création de compte pour: ${modal_title}
    # Remplir le champ email
    Fill Text    id=email    ${email}
    # Attendre que le bouton Enregistrer soit activé
    Wait For Elements State    id=btnSave    enabled    timeout=3s
    # Cliquer sur le bouton Enregistrer
    Click    id=btnSave
    # Attendre que la modale se ferme
    Wait For Elements State    xpath=//app-create-user-modal    detached    timeout=30s
