# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Settings ***
Documentation       Dictionnaire des données pour la suite de tests : IHM SC 1

Resource            ../resources/web/ihm_technical.resource


*** Variables ***
# Role : ADMINISTRATIVE_MANAGER - Gest. Admin (5)
# ${DEPARTEMENT}    88
&{KC_PROFIL_ADMIN_MANAGER_1}
...                                 login=${EMAIL_PREFIX}_${DEPARTEMENT}.super.referent@mail.com
...                                 password=
# Role : REFERENT - Referent ASE (1)
&{KC_PROFIL_REFERENT_3}
...                                 login=${EMAIL_PREFIX}_${DEPARTEMENT}.prenom.nom@referent.com
...                                 password=
# Verif textes Page Accueil
&{TC1_PAGE_ACCUEIL_TEXTES}
...                                 ligne_1_1=Louis Durand_06
...                                 ligne_1_3=ADMINISTRATIF
...                                 ligne_1_6=2
...                                 ligne_2_1=Julie Martin_06
...                                 ligne_3_1=Jean Bernard_06
...                                 ligne_4_1=Emma Petit_06
...                                 ligne_10_1=Paul Lemoine_06
...                                 ligne_10_5=Nantes
...                                 page_bottom=Éléments 1 à 10 sur 20
# Verif textes / libelles Page Accueil
&{TC1_PAGE_ACCUEIL_LIBELLES}
...                                 ligne_1_2=Assistant familial
...                                 ligne_1_4=Alice Lemoine
...                                 ligne_1_5=Nice
...                                 ligne_10_2=En attente
...                                 ligne_10_3=En attente
...                                 ligne_10_4=Sophie Lefevre
...                                 ligne_10_6=0
&{TC1_POPUP_SANTE_TAB1}             referent_input=Frederic Test Auto    # PopUp Sante Tab1 : Profil Medical
# PopUp Sante List Tab1 : Profil Medical
&{TC1_POPUP_SANTE_LIST_TAB1}
...                                 allergy_input_list=Peau,Pollens,
...                                 operation_input_list=Dents,Dos,
...                                 apareillage_input_list=Dentaire,
# PopUp Sante Tab2 : Medecin Traitant
&{TC1_POPUP_SANTE_TAB2}
...                                 medecin_nom_input=Nouveau Medecin
...                                 medecin_phone_input=06 23 45 67 89
# PopUp Sante Tab3 : Suivi medicaux
&{TC1_POPUP_SANTE_TAB3}
...                                 suvi_name_input=Suivi Nom
...                                 suivi_phone_input=07 23 45 67 89
...                                 suivi_suivi_input=Autre suivi
# PopUp Scolarite Tab1 : Etablissement
&{TC1_POPUP_SCOLARITE_TAB1}
...                                 etablissement_input=etablissement scolaire
...                                 adresse_input=Avenue de Cannes
...                                 telephone_input=06 12 34 56 78
...                                 lien_input=https://pronote.fr
&{TC1_POPUP_SCOLARITE_LIST_TAB1}    options_input_list=Math,Physique,    # PopUp Scolarite List Tab1
&{TC1_POPUP_SCOLARITE_TAB2}         cantine_lundi=True    # PopUp Scolarite Tab2 : periscolaire
# PopUp Scolarite Tab3 : Membres
&{TC1_POPUP_SCOLARITE_TAB3}
...                                 membres_name_input=Chef etablissement scolaire
...                                 membres_mail_input=chef@mail.com
...                                 membres_phone_input=06 12 34 56 78
...                                 membres_mobile_input=06 12 34 56 78
# PopUp Loisirs
&{TC1_POPUP_LOISIRS}
...                                 loisirs_name_input=nouveau loisirs Tennis
...                                 loisirs_responsable_input=prof de tennis
...                                 loisirs_mail_input=prof@mail.com
...                                 loisirs_phone_input=06 12 34 56 78
&{TC1_POPUP_LIST_LOISIRS}           loisirs_frequence_input_list=hebodomadaire,    # PopUp List Loisirs
# Verif textes Fiche Identite
&{TC1_FICHE_IDENTITE_TEXTES}
...    naissance=Nice
...    mail=louis.durand.${DEPARTEMENT}@mail.com
# PopUp Famille
&{TC1_POPUP_FAMILLE}
...                                 prenom_input=Nouveau
...                                 nom_input=Membre
...                                 mail_input=membre06@mail.com
...                                 phone_input=06 12 34 56 78
...                                 adresse_input=Adresse rue
...                                 complement_input=Complement Adresse1
...                                 complement_bis_input=Complement Adresse2
...                                 complement_input=Complement Adresse1
...                                 ville_input=Cannes
...                                 code_postal_input=06400
...                                 complement_dest_input=complement dest
...                                 date_naissance_input=18/02/2002
...                                 description_input=Description
# Verif textes tab Famille
&{TC1_FAMILLE_TEXTES}
...                                 familyName1=Claire Dupont
...                                 familyRelationLabel1=Parents
...                                 familyName2=Marc Leclerc
...                                 familyRelationLabel2=Parents
...                                 autorite_parental_1=Oui
...                                 autorite_parental_2=Oui
# Famille Tab Fratrie
&{TC1_FAMILLE_FRATRIE}
...                                 fratrie_name_1=Sophie Martineau
...                                 fratrie_relation_1=Sœur
...                                 fratrie_charge_1=-
...                                 fratrie_visite_1=Mensuel
# Famille Tab Memnbres
&{TC1_FAMILLE_MEMBRES}
...                                 membre_name_1=Olivier Dupuy
...                                 membre_relation_1=TUTEUR
...                                 membre_autorite_1=Non
&{TC2_DOCUMENTS}                    doc_name=MyDoc.pdf    doc_name1=MyDoc1.pdf    # Documents
&{TC3_DOCUMENTS}                    doc_name=MyDoc.pdf    doc_name1=MyDoc1.pdf    # Documents
# PopUp Album Souvenirs
&{TC4_PHOTO_INPUT_SOUVENIRS}
...                                 photo_nom_input=Photo Souvenir
...                                 photo_date_input=18/02/2002
...                                 photo_place_input=Sophia
...                                 photo_desc_input=Description Photo souvenir
&{TC4_PHOTO_TEXTES}                 album_text_1=0 souvenir    album_text_2=2 souvenir    # PopUp Album Souvenirs
