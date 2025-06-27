# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation       Dictionnaire des données pour la suite de tests : IHM SC 2
...                 - admin_structure1_06@mail.com
...                 - adm_structure1_all_06150@test.com
...
...                 - assistant_structure1_06@mail.com
...                 - ass_structure1_all_06150@test.com
...
...                 - sophie.lefevre@mail.com
...                 - prenom.nom@mail.com
Resource            ../resources/web/ihm_technical.resource


*** Variables ***

&{KC_PROFIL_ENFANT_1}               login=louis.durand.${DEPARTEMENT}@mail.com    password=   # Role : YOUNG enfant (7)

&{KC_PROFIL_ENFANT_2}               login=sophie.lefevre.${DEPARTEMENT}@mail.com    password=   # Role : YOUNG enfant (8)

&{KC_PROFIL_ENFANT_3}               login=prenom.nom.${DEPARTEMENT}@mail.com    password=   # Role : YOUNG enfant (9)

# Role : REFERENT - Referent ASE (1)
&{KC_PROFIL_REFERENT_2}
...    login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.nom@referent.com
...    password=
# Role : FAMILY (1) / prenom.nom_referent@ase.com , prenom.nom06@test.com
&{KC_PROFIL_FAMILY_3}
...    login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.nom06@parent.com
...    password=
# Role : EDUCATOR - Educateurs (6)
&{KC_PROFIL_EDUCATOR_4}
...    login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.nom@educator.com
...    password=
# Role : SUPERVISOR - Tuteur (9)
&{KC_PROFIL_SUPERVISOR_5}
...    login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.nom@tuteur.com
...    password=
# Role : DEPARTMENT MANAGER - Direction Dpt (4)
&{KC_PROFIL_DEPT_MANAGER_6}
...    login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.nom_dept@manager.com
...    password=
# Role : OFFICER - Delegue / Resp. ASE (3)
&{KC_PROFIL_OFFICER_7}
...    login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.nom_delegue06@officer.com
...    password=
# Role FAMILY_ASSISTANT - Assistant Familial (2) / prenom.noms06@test.com
&{KC_PROFIL_ASSISTANT_8}
...    login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.noms06@assistant.com
...    password=
# Verif textes profil enfant page accueil
&{TC1_PROFIL_ENFANT_TEXTES}
...    souvenirs=Mes souvenirs
...    events=Mes événements
...    documents=Mes documents
&{TC1_FICHE_IDENTITE_TEXTES}        naissance=Nice    mail=louis.durand.${DEPARTEMENT}@mail.com    # Verif textes Fiche Identite
# Verif textes tab Famille
&{TC1_FAMILLE_TEXTES}
...    familyName1=Claire Dupont
...    familyRelationLabel1=Parents
...    familyName2=Marc Leclerc
...    familyRelationLabel2=Parents
...    autorite_parental_1=Oui
...    autorite_parental_2=Oui
# Famille Tab Fratrie
&{TC1_FAMILLE_FRATRIE}
...    fratrie_name_1=Sophie Martineau
...    fratrie_relation_1=Sœur
...    fratrie_charge_1=-
...    fratrie_visite_1=Mensuel
# Famille Tab Memnbres
&{TC1_FAMILLE_MEMBRES}
...    membre_name_1=Olivier Dupuy
...    membre_relation_1=TUTEUR
...    membre_autorite_1=Non
&{TC2_POPUP_SANTE_TAB1}             referent_input=Frederic Test Auto    # PopUp Sante Tab1 : Profil Medical
# PopUp Sante List Tab1 : Profil Medical
&{TC2_POPUP_SANTE_LIST_TAB1}
...    allergy_input_list=Peau,Pollens,
...    operation_input_list=Dents,Dos,
...    apareillage_input_list=Dentaire,
# PopUp Sante Tab2 : Medecin Traitant
&{TC2_POPUP_SANTE_TAB2}
...    medecin_nom_input=Nouveau Medecin
...    medecin_phone_input=06 23 45 67 89
# PopUp Sante Tab3 : Suivi medicaux
&{TC2_POPUP_SANTE_TAB3}
...    suvi_name_input=Suivi Nom
...    suivi_phone_input=07 23 45 67 89
...    suivi_suivi_input=Autre suivi
# PopUp Scolarite Tab1 : Etablissement
&{TC2_POPUP_SCOLARITE_TAB1}
...    etablissement_input=etablissement scolaire
...    adresse_input=Avenue de Cannes
...    telephone_input=06 12 34 56 78
...    lien_input=https://pronote.fr
&{TC2_POPUP_SCOLARITE_LIST_TAB1}    options_input_list=Math,Physique,    # PopUp Scolarite List Tab1
&{TC2_POPUP_SCOLARITE_TAB2}         cantine_lundi=True    # PopUp Scolarite Tab2 : periscolaire
# PopUp Scolarite Tab3 : Membres
&{TC2_POPUP_SCOLARITE_TAB3}
...    membres_name_input=Chef etablissement scolaire
...    membres_mail_input=chef@mail.com
...    membres_phone_input=06 12 34 56 78
...    membres_mobile_input=06 12 34 56 78
# PopUp Loisirs
&{TC2_POPUP_LOISIRS}
...    loisirs_name_input=nouveau loisirs Tennis
...    loisirs_responsable_input=prof de tennis
...    loisirs_mail_input=prof@mail.com
...    loisirs_phone_input=06 12 34 56 78
&{TC2_POPUP_LIST_LOISIRS}           loisirs_frequence_input_list=Lundi,Vendredi,    # PopUp List Loisirs
&{TC2_FICHE_IDENTITE_TEXTES}        naissance=Nice    mail=louis.durand.${DEPARTEMENT}@mail.com    # Verif textes Fiche Identite
# PopUp Famille
&{TC2_POPUP_FAMILLE}
...    prenom_input=Nouveau
...    nom_input=Membre
...    mail_input=membre06@mail.com
...    phone_input=06 12 34 56 78
...    adresse_input=Adresse rue
...    complement_input=Complement Adresse1
...    complement_bis_input=Complement Adresse2
...    complement_input=Complement Adresse1
...    ville_input=Cannes
...    code_postal_input=06400
...    complement_dest_input=complement dest
...    date_naissance_input=18/02/2002
...    description_input=Description
# Verif textes tab Famille
&{TC2_FAMILLE_TEXTES}
...    familyName1=Claire Dupont
...    familyRelationLabel1=Parents
...    familyName2=Marc Leclerc
...    familyRelationLabel2=Parents
...    autorite_parental_1=Oui
...    autorite_parental_2=Oui
# Famille Tab Fratrie
&{TC2_FAMILLE_FRATRIE}
...    fratrie_name_1=Sophie Martineau
...    fratrie_relation_1=Sœur
...    fratrie_charge_1=-
...    fratrie_visite_1=Mensuel
# Famille Tab Memnbres
&{TC2_FAMILLE_MEMBRES}
...    membre_name_1=Olivier Dupuy
...    membre_relation_1=TUTEUR
...    membre_autorite_1=Non
&{TC3_FICHE_IDENTITE_TEXTES}        naissance=Nice    mail=louis.durand.${DEPARTEMENT}@mail.com    # Verif textes Fiche Identite
# Verif textes tab Famille
&{TC3_FAMILLE_TEXTES}
...    familyName1=Claire Dupont
...    familyRelationLabel1=Parents
...    familyName2=Marc Leclerc
...    familyRelationLabel2=Parents
...    autorite_parental_1=Oui
...    autorite_parental_2=Oui
# Famille Tab Fratrie
&{TC3_FAMILLE_FRATRIE}
...    fratrie_name_1=Sophie Martineau
...    fratrie_relation_1=Sœur
...    fratrie_charge_1=-
...    fratrie_visite_1=Mensuel
# Famille Tab Memnbres
&{TC3_FAMILLE_MEMBRES}
...    membre_name_1=Olivier Dupuy
...    membre_relation_1=TUTEUR
...    membre_autorite_1=Non
&{TC4_POPUP_SANTE_TAB1}             referent_input=Frederic Test Auto    # PopUp Sante Tab1 : Profil Medical
# PopUp Sante List Tab1 : Profil Medical
&{TC4_POPUP_SANTE_LIST_TAB1}
...    allergy_input_list=Peau,Pollens,
...    operation_input_list=Dents,Dos,
...    apareillage_input_list=Dentaire,
# PopUp Sante Tab2 : Medecin Traitant
&{TC4_POPUP_SANTE_TAB2}
...    medecin_nom_input=Nouveau Medecin
...    medecin_phone_input=06 23 45 67 89
# PopUp Sante Tab3 : Suivi medicaux
&{TC4_POPUP_SANTE_TAB3}
...    suvi_name_input=Suivi Nom
...    suivi_phone_input=07 23 45 67 89
...    suivi_suivi_input=Autre suivi
# PopUp Scolarite Tab1 : Etablissement
&{TC4_POPUP_SCOLARITE_TAB1}
...    etablissement_input=etablissement scolaire
...    adresse_input=Avenue de Cannes
...    telephone_input=06 12 34 56 78
...    lien_input=https://pronote.fr
&{TC4_POPUP_SCOLARITE_LIST_TAB1}    options_input_list=Math,Physique,    # PopUp Scolarite List Tab1
&{TC4_POPUP_SCOLARITE_TAB2}         cantine_lundi=True    # PopUp Scolarite Tab2 : periscolaire
# PopUp Scolarite Tab3 : Membres
&{TC4_POPUP_SCOLARITE_TAB3}
...    membres_name_input=Chef etablissement scolaire
...    membres_mail_input=chef@mail.com
...    membres_phone_input=06 12 34 56 78
...    membres_mobile_input=06 12 34 56 78
# PopUp Loisirs
&{TC4_POPUP_LOISIRS}
...    loisirs_name_input=nouveau loisirs Tennis
...    loisirs_responsable_input=prof de tennis
...    loisirs_mail_input=prof@mail.com
...    loisirs_phone_input=06 12 34 56 78
&{TC4_POPUP_LIST_LOISIRS}           loisirs_frequence_input_list=quotidien,    # PopUp List Loisirs
&{TC4_FICHE_IDENTITE_TEXTES}        naissance=Bordeaux    mail=-    # Verif textes Fiche Identite
# Verif textes tab Famille
&{TC4_FAMILLE_TEXTES}
...    familyName1=Jean Rousseau
...    familyRelationLabel1=Parents
...    autorite_parental_1=Oui
# PopUp Famille
&{TC4_POPUP_FAMILLE}
...    prenom_input=Nouveau
...    nom_input=Membre
...    mail_input=membre06@mail.com
...    phone_input=06 12 34 56 78
...    adresse_input=Adresse rue
...    complement_input=Complement Adresse1
...    complement_bis_input=Complement Adresse2
...    complement_input=Complement Adresse1
...    ville_input=Cannes
...    code_postal_input=06400
...    complement_dest_input=complement dest
...    date_naissance_input=18/02/2002
...    description_input=Description
&{TC5_POPUP_SANTE_TAB1}             referent_input=Frederic Test Auto    # PopUp Sante Tab1 : Profil Medical
# PopUp Sante List Tab1 : Profil Medical
&{TC5_POPUP_SANTE_LIST_TAB1}
...    allergy_input_list=Peau,Pollens,
...    operation_input_list=Dents,Dos,
...    apareillage_input_list=Dentaire,
# PopUp Sante Tab2 : Medecin Traitant
&{TC5_POPUP_SANTE_TAB2}
...    medecin_nom_input=Nouveau Medecin
...    medecin_phone_input=06 23 45 67 89
# PopUp Sante Tab3 : Suivi medicaux
&{TC5_POPUP_SANTE_TAB3}
...    suvi_name_input=Suivi Nom
...    suivi_phone_input=07 23 45 67 89
...    suivi_suivi_input=Autre suivi
# PopUp Scolarite Tab1 : Etablissement
&{TC5_POPUP_SCOLARITE_TAB1}
...    etablissement_input=etablissement scolaire
...    adresse_input=Avenue de Cannes
...    telephone_input=06 12 34 56 78
...    lien_input=https://pronote.fr
&{TC5_POPUP_SCOLARITE_LIST_TAB1}    options_input_list=Math,Physique,    # PopUp Scolarite List Tab1
&{TC5_POPUP_SCOLARITE_TAB2}         cantine_lundi=True    # PopUp Scolarite Tab2 : periscolaire
# PopUp Scolarite Tab3 : Membres
&{TC5_POPUP_SCOLARITE_TAB3}
...    membres_name_input=Chef etablissement scolaire
...    membres_mail_input=chef@mail.com
...    membres_phone_input=06 12 34 56 78
...    membres_mobile_input=06 12 34 56 78
# PopUp Loisirs
&{TC5_POPUP_LOISIRS}
...    loisirs_name_input=nouveau loisirs Tennis
...    loisirs_responsable_input=prof de tennis
...    loisirs_mail_input=prof@mail.com
...    loisirs_phone_input=06 12 34 56 78
&{TC5_POPUP_LIST_LOISIRS}           loisirs_frequence_input_list=Vendredi,    # PopUp List Loisirs
&{TC5_FICHE_IDENTITE_TEXTES}        naissance=Nice    mail=louis.durand.${DEPARTEMENT}@mail.com    # Verif textes Fiche Identite
# Verif textes tab Famille
&{TC5_FAMILLE_TEXTES}
...    familyName1=Claire Dupont
...    familyRelationLabel1=Parents
...    familyName2=Marc Leclerc
...    familyRelationLabel2=Parents
...    autorite_parental_1=Oui
...    autorite_parental_2=Oui
# Famille Tab Memnbres
&{TC5_FAMILLE_MEMBRES}
...    membre_name_1=Olivier Dupuy
...    membre_relation_1=TUTEUR
...    membre_autorite_1=Non
# PopUp Famille
&{TC5_POPUP_FAMILLE}
...    prenom_input=Nouveau
...    nom_input=Membre
...    mail_input=membre06@mail.com
...    phone_input=06 12 34 56 78
...    adresse_input=Adresse rue
...    complement_input=Complement Adresse1
...    complement_bis_input=Complement Adresse2
...    complement_input=Complement Adresse1
...    ville_input=Cannes
...    code_postal_input=06400
...    complement_dest_input=complement dest
...    date_naissance_input=18/02/2002
...    description_input=Description
# Verif textes Page Accueil
&{TC6_PAGE_ACCUEIL_TEXTES}
...    ligne_1_1=Louis Durand_06
...    ligne_1_3=ADMINISTRATIF
...    ligne_1_6=2
...    ligne_2_1=Jean Bernard_06
...    ligne_3_1=Sophie Lefevre_06
...    ligne_4_1=Clara Moreau_06
...    page_bottom=Éléments 1 à 4 sur 4
# Verif textes / libelles Page Accueil
&{TC6_PAGE_ACCUEIL_LIBELLES}
...    ligne_1_2=Assistant familial
...    ligne_1_4=Alice Lemoine
...    ligne_1_5=Nice
&{TC6_FICHE_IDENTITE_TEXTES}        naissance=Nice    mail=louis.durand.${DEPARTEMENT}@mail.com    # Verif textes Fiche Identite
# Verif textes tab Famille
&{TC6_FAMILLE_TEXTES}
...    familyName1=Claire Dupont
...    familyRelationLabel1=Parents
...    familyName2=Marc Leclerc
...    familyRelationLabel2=Parents
...    autorite_parental_1=Oui
...    autorite_parental_2=Oui
# Famille Tab Fratrie
&{TC6_FAMILLE_FRATRIE}
...    fratrie_name_1=Sophie Martineau
...    fratrie_relation_1=Sœur
...    fratrie_charge_1=-
...    fratrie_visite_1=Mensuel
# Famille Tab Memnbres
&{TC6_FAMILLE_MEMBRES}
...    membre_name_1=Olivier Dupuy
...    membre_relation_1=TUTEUR
...    membre_autorite_1=Non
# Verif textes Page Accueil
&{TC7_PAGE_ACCUEIL_TEXTES}
...    ligne_1_1=Louis Durand_06
...    ligne_1_3=ADMINISTRATIF
...    ligne_1_6=2
...    ligne_2_1=Julie Martin_06
...    ligne_3_1=Jean Bernard_06
...    ligne_4_1=Emma Petit_06
...    ligne_10_1=Paul Lemoine_06
...    ligne_10_5=Nantes
...    page_bottom=Éléments 1 à 10 sur 22
# Verif textes / libelles Page Accueil
&{TC7_PAGE_ACCUEIL_LIBELLES}
...    ligne_1_2=Assistant familial
...    ligne_1_4=Alice Lemoine
...    ligne_1_5=Nice
...    ligne_10_2=En attente
...    ligne_10_3=En attente
...    ligne_10_4=Sophie Lefevre
...    ligne_10_6=0
&{TC7_FICHE_IDENTITE_TEXTES}        naissance=Nice    mail=louis.durand.${DEPARTEMENT}@mail.com    # Verif textes Fiche Identite
&{TC7_POPUP_SANTE_TAB1}             referent_input=Frederic Test Auto    # PopUp Sante Tab1 : Profil Medical
# PopUp Sante List Tab1 : Profil Medical
&{TC7_POPUP_SANTE_LIST_TAB1}
...    allergy_input_list=Peau,Pollens,
...    operation_input_list=Dents,Dos,
...    apareillage_input_list=Dentaire,
# PopUp Sante Tab2 : Medecin Traitant
&{TC7_POPUP_SANTE_TAB2}
...    medecin_nom_input=Nouveau Medecin
...    medecin_phone_input=06 23 45 67 89
# PopUp Sante Tab3 : Suivi medicaux
&{TC7_POPUP_SANTE_TAB3}
...    suvi_name_input=Suivi Nom
...    suivi_phone_input=07 23 45 67 89
...    suivi_suivi_input=Autre suivi
# PopUp Scolarite Tab1 : Etablissement
&{TC7_POPUP_SCOLARITE_TAB1}
...    etablissement_input=etablissement scolaire
...    adresse_input=Avenue de Cannes
...    telephone_input=06 12 34 56 78
...    lien_input=https://pronote.fr
&{TC7_POPUP_SCOLARITE_LIST_TAB1}    options_input_list=Math,Physique,    # PopUp Scolarite List Tab1
&{TC7_POPUP_SCOLARITE_TAB2}         cantine_lundi=True    # PopUp Scolarite Tab2 : periscolaire
# PopUp Scolarite Tab3 : Membres
&{TC7_POPUP_SCOLARITE_TAB3}
...    membres_name_input=Chef etablissement scolaire
...    membres_mail_input=chef@mail.com
...    membres_phone_input=06 12 34 56 78
...    membres_mobile_input=06 12 34 56 78
# PopUp Loisirs
&{TC7_POPUP_LOISIRS}
...    loisirs_name_input=nouveau loisirs Tennis
...    loisirs_responsable_input=prof de tennis
...    loisirs_mail_input=prof@mail.com
...    loisirs_phone_input=06 12 34 56 78
&{TC7_POPUP_LIST_LOISIRS}           loisirs_frequence_input_list=Lundi,Vendredi,    # PopUp List Loisirs
# Verif textes tab Famille
&{TC7_FAMILLE_TEXTES}
...    familyName1=Claire Dupont
...    familyRelationLabel1=Parents
...    familyName2=Marc Leclerc
...    familyRelationLabel2=Parents
...    autorite_parental_1=Oui
...    autorite_parental_2=Oui
# Famille Tab Fratrie
&{TC7_FAMILLE_FRATRIE}
...    fratrie_name_1=Sophie Martineau
...    fratrie_relation_1=Sœur
...    fratrie_charge_1=-
...    fratrie_visite_1=Mensuel
# Famille Tab Memnbres
&{TC7_FAMILLE_MEMBRES}
...    membre_name_1=Olivier Dupuy
...    membre_relation_1=TUTEUR
...    membre_autorite_1=Non
# PopUp Famille
&{TC7_POPUP_FAMILLE}
...    prenom_input=Nouveau
...    nom_input=Membre
...    mail_input=membre06@mail.com
...    phone_input=06 12 34 56 78
...    adresse_input=Adresse rue
...    complement_input=Complement Adresse1
...    complement_bis_input=Complement Adresse2
...    complement_input=Complement Adresse1
...    ville_input=Cannes
...    code_postal_input=06400
...    complement_dest_input=complement dest
...    date_naissance_input=18/02/2002
...    description_input=Description
&{TC8_POPUP_SANTE_TAB1}             referent_input=Frederic Test Auto    # PopUp Sante Tab1 : Profil Medical
# PopUp Sante List Tab1 : Profil Medical
&{TC8_POPUP_SANTE_LIST_TAB1}
...    allergy_input_list=Peau,Pollens,
...    operation_input_list=Dents,Dos,
...    apareillage_input_list=Dentaire,
# PopUp Sante Tab2 : Medecin Traitant
&{TC8_POPUP_SANTE_TAB2}
...    medecin_nom_input=Nouveau Medecin
...    medecin_phone_input=06 23 45 67 89
# PopUp Sante Tab3 : Suivi medicaux
&{TC8_POPUP_SANTE_TAB3}
...    suvi_name_input=Suivi Nom
...    suivi_phone_input=07 23 45 67 89
...    suivi_suivi_input=Autre suivi
# PopUp Scolarite Tab1 : Etablissement
&{TC8_POPUP_SCOLARITE_TAB1}
...    etablissement_input=etablissement scolaire
...    adresse_input=Avenue de Cannes
...    telephone_input=06 12 34 56 78
...    lien_input=https://pronote.fr
&{TC8_POPUP_SCOLARITE_LIST_TAB1}    options_input_list=Math,Physique,    # PopUp Scolarite List Tab1
&{TC8_POPUP_SCOLARITE_TAB2}         cantine_lundi=True    # PopUp Scolarite Tab2 : periscolaire
# PopUp Scolarite Tab3 : Membres
&{TC8_POPUP_SCOLARITE_TAB3}
...    membres_name_input=Chef etablissement scolaire
...    membres_mail_input=chef@mail.com
...    membres_phone_input=06 12 34 56 78
...    membres_mobile_input=06 12 34 56 78
# PopUp Loisirs
&{TC8_POPUP_LOISIRS}
...    loisirs_name_input=nouveau loisirs Tennis
...    loisirs_responsable_input=prof de tennis
...    loisirs_mail_input=prof@mail.com
...    loisirs_phone_input=06 12 34 56 78
&{TC8_POPUP_LIST_LOISIRS}           loisirs_frequence_input_list=Lundi,Vendredi,    # PopUp List Loisirs
&{TC8_FICHE_IDENTITE_TEXTES}        naissance=Lyon    mail=-    # Verif textes Fiche Identite
# PopUp Famille
&{TC8_POPUP_FAMILLE}
...    prenom_input=Nouveau
...    nom_input=Membre
...    mail_input=membre06@mail.com
...    phone_input=06 12 34 56 78
...    adresse_input=Adresse rue
...    complement_input=Complement Adresse1
...    complement_bis_input=Complement Adresse2
...    complement_input=Complement Adresse1
...    ville_input=Cannes
...    code_postal_input=06400
...    complement_dest_input=complement dest
...    date_naissance_input=18/02/2002
...    description_input=Description

&{TC9_POPUP_CENTRE_INTERETS_TAB1}
# Libellés à vérifier
...    label_couleur=Ma couleur préférée
...    label_animal=Mon animal préféré

&{TC9_POPUP_CENTRE_INTERETS_TAB2}
...    label_aliments_preferes=Ce que j'adore manger
...    label_aliments_non_aimes=Ce que je n'aime pas manger

&{TC9_POPUP_CENTRE_INTERETS_TAB3}
...    label_musique=Mes musiques ou artistes préférés
...    label_series=Mes séries ou films préférés
...    label_livres=Mes livres ou bandes dessinées préférés
...    label_passe_temps=Mes passe-temps


&{TC9_POPUP_CENTRE_INTERETS_TAB1_TEXTES}
...    champs_couleur=Rouge
...    champs_animal=Chat

&{TC9_POPUP_CENTRE_INTERETS_TAB2_TEXTES}
...    champs_aliments_preferes_input=Pizza Pâtes
...    champs_aliments_non_aimes_input=Brocoli Épinards

&{TC9_POPUP_CENTRE_INTERETS_TAB3_TEXTES}
...    champs_musique_input=Pop Rock
...    champs_series_input=Stranger Things
...    champs_livres_input=Harry Potter
...    champs_passe_temps_input=Football Jeux vidéo

&{LOCATORS_CARACTERE}    champ_peurs=araigné    champ_situations_problematiques=probléme    champ_situations_apaisantes=musique    champ_comportement_autres=mechant    champ_communication_autres=test

&{SOMMEIL_VALUES}
...    champs_rituel_eveil=21h30
...    champs_rituel_coucher=7h15

&{HYGIENE_VALUES}
...    champs_enuresie=se brosse les dents seul
...    champs_encopresie=douche quotidienne
...    champs_autonomie_toilette=soir uniquement
...    champs_autres_precisions_hygiene=aime eau chaude

&{REPAS_VALUES}
# ...    champs_regime_alimentaire=sans gluten
...    select_champs_regime_alimentaire=médical
...    champs_petit_dejeuner=mange lentement
...    champs_dejeuner=adore les fruits
...    champs_gouter=aime pas les légumes verts
...    champs_diner=adore les pâtes

&{LOCATOR}

&{LOCATORS_CARACTERE_TEXTES}    habitudes=Habitudes de vie   caractere_enfant=Caractère de l’enfant    sommeil=Sommeil   hygiene=Hygiène   repas=Repas    titre_caractere_enfant=Caractère de l’enfant


&{HABITUDES_VIE_VALUES}    peurs=araigné
...                        situations_problematiques=probléme
...                        situations_apaisantes=musique
...                        comportement_autres=mechant
...                        communication_autres=test
...                        rituel_eveil=21h30
...                        rituel_coucher=7h15
...                        enuresie=se brosse les dents seul
...                        encopresie=douche quotidienne
...                        autonomie_toilette=soir uniquement
...                        autres_precisions_hygiene=aime eau chaude
...                        regime_alimentaire=médical
...                        petit_dejeuner=mange lentement
...                        dejeuner=adore les fruits
...                        gouter=aime pas les légumes verts
...                        diner=adore les pâtes
