# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation       Suite de tests relative à la fonctionnalité suivante : Parcours Autonomie
Resource            ../resources/web/ihm_technical.resource

*** Variables ***
&{jeune}
...                         login=sophie.lefevre.${DEPARTEMENT}@mail.com
...                         password=

&{KC_profil_referent_2}
...                         login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.nom@referent.com
...                         password=
