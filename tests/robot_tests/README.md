# Installation de l'environnement de test Robot Framework

## Local

### Pré-requis à installer

- Python 3.8+ : [3.11.5 recommandée](https://www.python.org/ftp/python/3.11.5/python-3.11.5-amd64.exe)
  - NB : Bien cocher l'ajout de Python dans le PATH lors de l'installation
- Node 18/20 LTS (pour les tests WEB avec Browser Library (Playwright))  : [18.18.0 recommandée](https://nodejs.org/dist/v18.18.0/node-v18.18.0-x64.msi)
- [Git](https://git-scm.com/downloads/win)
- [Sourcetree (Git GUI)](https://www.sourcetreeapp.com/)
- [VS Code (IDE)](https://code.visualstudio.com/docs/?dv=win64user)

### Configuration de l'environnement de test

1. Cloner le répertoire de test via Sourcetree (cf. rubrique "Aide" dans la documentation Confluence relative à l'installation de l'environnement de test)
2. Ouvrir le projet de test (jdc-test-auto) avec VS Code : File > Open Folder..
3. Une fois le projet ouvert, une notification de recommandations d'extensions devrait apparaitre.
    - Si c'est le cas , cliquer sur "Install"
    - sinon :
        - Ouvrir la palette de commande : CMD + Shift + P
        - Entrer Show Recommended Extensions et installer les extensions affichées
4. Paramétrer l'extension **RobotCode** (cf. rubrique "Aide" dans la documentation Confluence relative à l'installation de l'environnement de test)
   - Une fois fait, fermer et relancer VS Code (le projet de test devrait se charger automatiquement).
5. Ouvrir un terminal : Terminal > New Terminal
6. Créer un environnement virtuel python
    - > python -m venv .venv
7. Activer l'environnement
    - > .\activate
8. Installer Robot Framework et les différentes librairies nécessaires (respecter l'ordre)
    - > pip install -r requirements.txt
    - > pip install robotframework-browser==18.0.0
    - > rfbrowser init
