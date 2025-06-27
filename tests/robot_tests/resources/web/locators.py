# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

from codecs import BOM_UTF16


page_keycloak_locators = {
    "elements" : {
        "KC_login_locator" : "id=kc-form-login-id",
        "KC_password_locator" : "id=kc-form-login-password",
	"KC_connexion_locator" : "id=kc-form-buttons",
    }, 
}

menu_navigation_links = {
    "elements" : {
        "accueil_link" : "id=menu-home-link",
        "profil_link" : "id=menu-profil-link",
        "souvenirs_link" : "id=menu-souvenir-link",
        "documents_link" : "id=menu-document-link",
        "agenda_link" : "id=menu-agenda-link",
        "repertoire_link" : "id=menu-contacts-link",
        "notification_link" : "id=menu-notif-link",
    },
}

menu_burger = {
    "elements" : {
	"croix_icon" : "id=close-menu-icon",
	"logout" : "id=logout-btn",
	"quitter" : "id=back-to-children-text",
	"open" : "id=burger-bouton-section",
	"accueil" : "id=menu-home-text >> 'Accueil'",
	"profil_enfant" : "id=menu-profil-text >> 'Profil enfant'",
	"souvenirs" : "id=menu-souvenir-text >> 'Souvenirs'",
	"documents" : "id=menu-document-text >> 'Documents'",
	"agenda" : "id=menu-agenda-text >> 'Agenda'",
	"repertoire" : "id=menu-repertoire-text >> 'Repertoire'",
	"autonomie" : "id=menu-autonomie-text >> 'Autonomie'",
    },
}

page_accueil = {
    "elements" : {
	"page_ok" : "id=headerTitle >> 'Enfants'",
	"espace_enfant_0" : "//span >> 'Voir le profil'",
	"espace_enfant_1" : "//span >> 'Accéder à l\'espace'",
	"create_enfant" : "id=createUserModal-280",
	"lien_enfant_0" : "id=profile_0",
	"button_espace" : "//button[contains(.,\"Accéder à l'espace\")]",
	"mail_input" : "id=email",
	"enregistrer" : "id=btnSave",
	"annuler" : "id=btnCancel",
	"croix_icon" : "id=modalClose",
	"create_ok" : "id=user-created-280",
	"ligne_1_1" : "//td >> text=",
	"ligne_1_2" : "//td >> text='Assistant familial' >> nth=1",
	"ligne_1_3" : "//td >> text=",
	"ligne_1_4" : "//td >> text='Alice Lemoine' >> nth=0",
	"ligne_1_5" : "//td >> text='Nice' >> nth=0",
	"ligne_1_6" : "//td >> text=",
 	"ligne_2_1" : "//td >> text=",
	"ligne_3_1" : "//td >> text=",
	"ligne_4_1" : "//td >> text=",
	"ligne_10_1" : "//td >> text=",
	"ligne_10_2" : "//td >> text='En attente' >> nth=9",
	"ligne_10_3" : "//td >> text='En attente' >> nth=10",
	"ligne_10_4" : "//td >> text='Sophie Lefevre' >> nth=2",
	"ligne_10_5" : "//td >> text=",
	"ligne_10_6" : "//td >> text='0' >> nth=7",
	"page_bottom" : "//span >> text=",
	"prev_page" : "id=previousPage",
	"next_page" : "id=nextPage",
	"pages" : "id=nextPage >> //parent::li",
	"page_1" : "id=page_1",
	"page_2" : "id=page_2",
    },
}

profil_enfant = {
    "elements" : {
	"fiche_identite" : "id=ficheIdentiteNavItem",
	"famille" : "id=familleNavItem",
	"portrait" : "id=personnaliteNavItem",
	"habitudes" : "id=habitudesNavItem",
	"parcours" : "id=parcoursNavItem",
	"accueil" : "id=menu-home-text >> 'Accueil'",
	"acceuil_icon" : "id=menu-home-icon",
	"souvenirs" : "id=identityTitle >> 'Mes souvenirs'",
	"souvenirs_voir" : "id=btn_see_more",
	"events" : "id=identityTitle >> 'Mes événements'",
	"parcours_voir" : "id=showLifePath >> //span[contains(text(),'Voir mon parcours de vie')",
	"agenda_voir" : "id=showLifePath >> //span[contains(text(),'Voir mon agenda')]",
	"documents" : "id=identityTitle >> 'Mes documents'",
	"documents_voir" : "id=userEditIdentite >> //span[contains(text(),'Voir tous mes documents')",
	"espace_enfant_0" : "//span[contains(text(),'Voir le profil')] >> //parent::button",
	"espace_enfant_1" : "//span >> 'Voir le profil' >> parent::button",
    },
}

fiche_identite = {
    "elements" : {
	"information_identite" : "id=ficheIdentiteNavItem",
	"sante" : "id=healthLink",
	"scolarite" : "id=educationLink",
	"loisirs" : "id=hobbiesLink",
	"haut_de_page" : "id=backToTopBtn",
	"naissance" : "id=placeOfBirthValue",
	"mail" : "id=emailValue",
    },
}

popup_sante = {
    "elements" : {
	"modifier" : "id=editHealthButton",
	"close_icon" : "id=modal-close-btn",
	"annuler" : "id=cancel-btn",
	"enregistrer" : "id=save-btn",
	"tab_profil_medical" : {
		"profil_medical" : "id=tab-profil-btn",
		"referent_input" : "id=referent",
		"allergy_input_list" : "id=allergy-input",
		"operation_input_list" : "id=operation-input",
		"apareillage_input_list" : "id=appareillage-input",
	},
	"tab_profil_medecin" : {
		"profil_medecin" : "id=tab-medecinTrait-btn",
		"medecin_nom_input" : "id=medecinName",
		"medecin_phone_input" : "id=medecinPhone",
	},
	"tab_profil_suivi_med" : {
		"profil_suivi_med" : "id=tab-suiviMedic-btn",
		"suivi_add" : "id=add-suivi-btn",
		"suivi_nouveau" : "//button[contains(text(),'999')]",
		"suivi_supprimer" : "id=btn-remove-suivi",
		"suvi_name_input" : "id=name",
		"suivi_phone_input" : "id=medecinPhone",
		"suivi_suivi_input" : "id=suivi",
		"suvi_specialiste_list" : "id=specialite",
	},
    },
}

popup_scolarite = {
    "elements" : {
	"modifier" : "id=editEducationButton",
	"close_icon" : "id=modal-close-btn",
	"annuler" : "id=cancel-btn",
	"enregistrer" : "id=save-btn",
	"annee_scolaire" : "id=school-year-select",
	"tab_etablissement" : {
		"etablissement" : "id=tab-etablissement-btn",
		"etablissement_input" : "id=etablissement",
		"adresse_input" : "id=adresse",
		"telephone_input" : "id=telephone",
		"lien_input" : "id=lien-pronote",
		"options_input_list" : "id=options >> //input[contains(@placeholder,'Ajouter une option')]",
		"classe_list" : "id=classe",
	},
	"tab_periscolaire" : {
		"periscolaire" : "id=tab-periscolaire-btn",
		"cantine_lundi" : "id=btn-cafeteriaDays >> 'Lundi'",
		"cantine_mardi" : "id=btn-cafeteriaDays >> 'Mardi'",
		"cantine_mercredi" : "id=btn-cafeteriaDays >> 'Mercredi'",
		"cantine_jeudi" : "id=btn-cafeteriaDays >> 'Jeudi'",
		"cantine_vendredi" : "id=btn-cafeteriaDays >> 'Vendredi'",
		"attendance_lundi" : "id=btn-attendanceDays >> 'Lundi'",
		"attendance_mardi" : "id=btn-attendanceDays >> 'Mardi'",
		"attendance_mercredi" : "id=btn-attendanceDays >> 'Mercredi'",
		"attendance_jeudi" : "id=btn-attendanceDays >> 'Jeudi'",
		"attendance_vendredi" : "id=btn-attendanceDays >> 'Vendredi'",
	},
	"tab_membres" : {
		"membres" : "id=tab-membres-btn",
		"membres_add" : "//button[contains(text(),'Ajouter')]",
		"membres_nouveau" : "//button[contains(text(),'999')]",
		"membres_supprimer" : "id=btn-remove-member",
		"membres_name_input" : "id=name",
		"membres_fonction_list" : "id=fonction",
		"membres_mail_input" : "id=email",
		"membres_phone_input" : "id=phone",
		"membres_mobile_input" : "id=mobile",
	},
    },
}

popup_loisirs = {
    "elements" : {
	"modifier" : "id=editHobbiesButton",
	"close_icon" : "id=modal-close-btn",
	"annuler" : "id=cancel-btn",
	"enregistrer" : "id=save-btn",
	"nouveau" : "//button[contains(text(),'999')]",
	"loisirs_add" : "id=add-hobby-btn",
	"loisirs_supprimer" : "id=remove-hobby-btn",
	"loisirs_name_input" : "id=hobby-name",
	"loisirs_frequence_input_list" : "id=frequency-input",
	"loisirs_responsable_input" : "id=manager-name",
	"loisirs_mail_input" : "id=manager-email",
	"loisirs_phone_input" : "id=manager-phone",
    },
}

famille = {
    "elements" : {
	"famille_section" : "id=familyLink",
	"fratrie_section" : "id=fraticeLink",
	"membres_section" : "id=autreLink",
	"tab_famille" : {
		"familyName1" : "id=familyName >> text=",
		"familyRelationLabel1" : "id=familyRelationLabel >> text=",
		"familyName2" : "id=familyName >> text=",
		"familyRelationLabel2" : "id=familyRelationLabel >> text=",
		"autorite_parental_1" : "id=familyParentalAuthorityValue >> text=",
		"autorite_parental_2" : "id=familyParentalAuthorityValue >> text=",
	},
	"tab_fratrie" : {
		"fratrie_name_1" : "id=familyName-0 >> text=",
		"fratrie_relation_1" : "id=relationLabel-0 >> text=",
		"fratrie_charge_1" : "id=priseEnCharge-0 >> text=",
		"fratrie_visite_1" : "id=visiteFratrie-0 >> text=",
	},
	"tab_membres" : {
		"membre_name_1" : "id=familyName-0 >> text=",
		"membre_relation_1" : "id=relationLabel-0 >> text=",
		"membre_autorite_1" : "id=parentalAuthority-0 >> text=",
	},
    },
}

popup_famille = {
    "elements" : {
	"modifier" : "id=btn-update-otherfamily",
	"close_icon" : "id=modal-close-btn",
	"annuler" : "id=cancel-btn",
	"enregistrer" : "id=save-btn",
	"ajouter" : "id=add-family-btn",
	"nouveau" : "//button[contains(text(),'999')]",
	"supprimer" : "id=remove-family-btn",
	"prenom_input" : "id=firstName",
	"nom_input" : "id=lastName",
	"lien_input_list" : "id=relationShip",
	"mail_input" : "id=email",
	"phone_input" : "id=phone",
	"adresse_input" : "id=principalAddress",
	"complement_input" : "id=addressAdditionalDetails",
	"complement_bis_input" : "id=addressAdditionalDetails2",
	"ville_input" : "id=city",
	"code_postal_input" : "id=postalCode",
	"complement_dest_input" : "id=additionalRecipientDetails",
	"date_naissance_input" : "id=dateRange",
	"description_input" : "id=relationDescription",
    },
}

portrait = { 
    "elements" : {
	"portrait" : "id=personnaliteLink",
	"caractere" : "id=myCaractereLink",
	"caractere_enfant" : "id=caratereChildLink",
	"interets" : "id=centerOfInterestLink",
    },
}

popup_caractere = {
    "elements" : {
	"modifier" : "id=editMyCaractereButton",
    },
}

popup_interets = {
    "elements": {
        "modifier": "id=editCenterOfInterestButton",
        "title": "id=modal-title",
        "couleur_animal": {
            "tab": "id=tab-couleurEtAnimal-btn",
            "champs_couleur": "id=couleur",
            "champs_animal": "id=animal",
			"label_couleur": "id=couleur-label",
			"label_animal": "id=animal-label",
        },
        "alimentation": {
            "tab": "id=tab-alimentation-btn",
            "label_aliments_preferes": "id=favorite-food-label",
            # "aliments_preferes_subtitle": "id=favorite-food-subtitle",
            # "aliments_preferes_conteneur": "id=mange",
            "champs_aliments_preferes_input": "id=favorite-food-input",
            "label_aliments_non_aimes": "id=disliked-food-label",
            # "aliments_non_aimes_subtitle": "id=disliked-food-subtitle",
            # "aliments_non_aimes_conteneur": "id=mangePas",
            "champs_aliments_non_aimes_input": "id=disliked-food-input"
        },
        "divertissement": {
            "tab": "id=tab-divertissement-btn",
            "label_musique": "id=favorite-music-label",
            # "musique_subtitle": "id=favorite-music-subtitle",
            # "musique_conteneur": "id=musique",
            "champs_musique_input": "id=favorite-music-input",
            "label_series": "id=favorite-serie-label",
            # "series_subtitle": "id=favorite-serie-subtitle",
            # "series_conteneur": "id=serie",
            "champs_series_input": "id=favorite-serie-input",
            "label_livres": "id=favorite-book-label",
            # "livres_subtitle": "id=favorite-book-subtitle",
            # "livres_conteneur": "id=livre",
            "champs_livres_input": "id=favorite-book-input",
            "label_passe_temps": "id=favorite-hobby-label",
            # "passe_temps_subtitle": "id=favorite-hobby-subtitle",
            # "passe_temps_conteneur": "id=temps",
            "champs_passe_temps_input": "id=favorite-hobby-input"
		},
        "enregistrer": "id=save-btn",
        
    }
}

carte_interets_displayed = {
    "elements": {
        "body": "id=centerOfInterestCardBody",
        "couleur_animal": {
            "couleur_section": "id=couleurPreferee",
            "couleur_label": "id=couleurPrefereeLabel",
            "champs_couleur": "id=couleurPrefereeValue >> text=",
            "champs_animal_section": "id=animalPrefere",
            "animal_label": "id=animalPrefereLabel",
            "champs_animal": "id=animalPrefereValue >> text="
        },
        "alimentation": {
            "aliments_preferes_section": "id=ceQuilAdoreManger",
            "aliments_preferes_label": "id=ceQuilAdoreMangerLabel",
            "champs_aliments_preferes_input": "id=ceQuilAdoreMangerValue  >> text=",
            "aliments_preferes_item_0": "id=ceQuilAdoreManger-0",  # Pizza
            "aliments_preferes_item_1": "id=ceQuilAdoreManger-1",  # Pâtes
            "aliments_non_aimes_section": "id=ceQuilNaimePasManger",
            "aliments_non_aimes_label": "id=ceQuilNaimePasMangerLabel",
            "champs_aliments_non_aimes_input": "id=ceQuilNaimePasMangerValue >> text=",
            "aliments_non_aimes_item_0": "id=ceQuilNaimePasManger-0",  # Brocoli
            "aliments_non_aimes_item_1": "id=ceQuilNaimePasManger-1"   # Épinards
        },
        "divertissement": {
            "musique_section": "id=musiquesOuArtistesPreferes",
            "musique_label": "id=musiquesOuArtistesPreferesLabel",
            "champs_musique_input": "id=musiquesOuArtistesPreferesValue  >> text=",
            "musique_item_0": "id=musiquesOuArtistesPreferes-0",  # Pop
            "musique_item_1": "id=musiquesOuArtistesPreferes-1",  # Rock
            "series_section": "id=seriesOuFilmsPreferes",
            "series_label": "id=seriesOuFilmsPreferesLabel",
            "champs_series_input": "id=seriesOuFilmsPreferesValue >> text=",
            "series_item_0": "id=seriesOuFilmsPreferes-0",  # Stranger Things
            "livres_section": "id=livresOuBandesDessineesPreferes",
            "livres_label": "id=livresOuBandesDessineesPreferesLabel", 
            "champs_livres_input": "id=livresOuBandesDessineesPreferesValue >> text=",
            "livres_item_0": "id=livresOuBandesDessineesPreferes-0",  # Harry Potter
            "passe_temps_section": "id=passeTemps",
            "passe_temps_label": "id=passeTempsLabel",
            "champs_passe_temps_input": "id=passeTempsValue >> text=",
            "passe_temps_item_0": "id=passeTemps-0",  # Football
            "passe_temps_item_1": "id=passeTemps-1"   # Jeux vidéo
        }
    }
}

habitudes = {
    "elements" : {
	"habitudes" : "id=habitudesNavItem",
	"caractere_enfant" : "id=caratereChildLink",
	"sommeil" : "id=sleepNavItem",
	"hygiene" : "id=hygieneNavItem",
	"repas" : "id=mealNavItem",
    "titre_caractere_enfant" : "id=caratereChildTitle",
    },
}

popup_caractere_enfant = {
    "elements" : {
        # "modal_body": "id=modal-body",
        # "formulaire": "id=centerOfInterest-form",
        # "section_caractere": "id=couleurEtAnimal-section",
        "modifier": "id=editCaratereChildButton",

        "champ_peurs": "//input[@id='peurs']",
        # "groupe_peurs": "id=peurs-form-group",

        "champ_situations_problematiques": "//input[@id='situationsProblematique']",
        # "groupe_situations_problematiques": "id=situationsProblematique-form-group",

        "champ_situations_apaisantes": "//input[@id='situationsApaisantes']",
        # "groupe_situations_apaisantes": "id=situationsApaisantes-form-group",

        "champ_comportement_autres": "//input[@id='comportementAvecLesAutres']",
        # "groupe_comportement_autres": "id=comportementAvecLesAutres-form-group",

        "champ_communication_autres": "//input[@id='communicationAvecLesAutres']",
        # "groupe_communication_autres": "id=communicationAvecLesAutres-form-group"
        "enregistrer": "id=save-btn",
    },
}

popup_sommeil = {
    "elements" : {
		"modifier" : "id=editSleepButton",
		"champs_rituel_eveil": "//input[@id='morningRitual']",
		"champs_rituel_coucher": "//input[@id='bedTimeRitual']",
        "enregistrer": "id=btnSave",
        
    },
}

popup_hygiene = {
    "elements" : {
	"modifier" : "id=editHygieneButton",
	"champs_enuresie": "//input[@id='enuresis']",
	"champs_encopresie": "//input[@id='encopresis']",
	"champs_autonomie_toilette": "//input[@id='bodyCare']",
	"champs_autres_precisions_hygiene": "//input[@id='other']",
	"enregistrer": "id=btnSave",
    },
}

popup_repas = {
    "elements" : {
	"modifier" : "id=editMealButton",
	"select_champs_regime_alimentaire": "//select[@id='diet']",
	"champs_petit_dejeuner": "//input[@id='breakfast']",
	"champs_dejeuner": "//input[@id='lunch']",
	"champs_gouter": "//input[@id='snack']",
	"champs_diner": "//input[@id='dinner']",
	"enregistrer": "id=btnSave",
    },
}

parcours = {
    "elements" : {
	"filtre_recherche_input" : "id=searchEvent",
	"ajouter_date" : "id=addDateButton",
	"close_icon" : "id=closeModal",
	"annuler" : "id=cancelButton",
	"enregistrer" : "id=saveButton",
	"evenement" : "",
	"demarche" : "",
	"modifier" : "",
	"supprimer" : "id=deleteEvent_0",
	"tab_evenement" : {
		"name_input" : "id=name",
		"category_list" : "id=category",
		"date_input" : "id=dateRange",
		"lien_input" : "id=lienUrl",
		"lieu_input" : "id=place",
		"commentaire_input" : "id=commentaire",
	},
	"tab_demarche" : {
		"name_input" : "id=name",
		"category_list" : "id=category",
		"date_input" : "id=dateRange",
		"lien_input" : "id=lienUrl",
		"radio_oui" : "id=demarcheOui",
		"radio_non" : "id=demarcheNon",
		"commentaire_input" : "id=commentaire",
	},
    },
}

documents = {
    "elements" : {
	"titre" : "id=headerTitle",
	"recherche_input" : "id=input_search",
	"administratif" : "id=anchor_Administratif",
	"ase" : "id=anchor_ASE",
	"juridique" : "id=anchor_Documents juridiques",
	"sante" : "id=anchor_Santé",
	"scolarite" : "id=anchor_Scolarité",
	"autres" : "id=anchor_Autres",
	"cadre_administratif" : {
		"importer_admin" : "id=btn_import_Administratif",
		"acte" : "id=btn_import_Acte de naissance",
		"attestation1" : "id=btn_import_Attestation CAF",
		"attestation2" : "id=btn_import_Attestation de responsabilité civile",
		"livret" : "id=btn_import_Livret de famille",
		"tout" : "id=see_all_Administratif",
		"cni" : "id=btn_import_Pièces d'identité (CNI ou passeport)",
		"annuler" : "//span[contains(text(),'Annuler')]",
		"importer" : "//button[contains(text(),'Importer')]",
		"fichiers" : "id=fileDropRef",
		"doc_renommer" : "id=btn_rename_MyDoc.pdf",
		"doc_name_input" : "id=documentName",
		"doc_annuler" : "//button[contains(text(),'Annuler')]",
		"doc_enregistrer" : "//button[contains(text(),'Enregistrer')]",
		"acte_drop" : "id=doc_dropdown_Acte de naissance",
		"acte_supprimer" : "id=btn_delete_Acte de naissance",
		"doc_1" : "id=doc_dropdown_MyDoc.pdf",
		"doc_1_drop" : "id=doc_dropdown_MyDoc1.pdf",
		"doc_1_supprimer" : "id=btn_delete_MyDoc1.pdf",
	},
    },
}

souvenirs = {
    "elements" : {
	"mes_albums" : "id=memories-albums",
	"tous_albums" : "id=all-memories",
	"creer" : "id=create-album-button",
	"renommer" : "id=rename-album",
	"supprimer" : "id=delete-album",
	"annuler" : "id=btn-cancel",
	"album_creer" : "id=btn-submit",
	"album_croix" : "id=btn-close",
	"album_titre" : "id=headerTitle",
	"lien_retour" : "id=all-memories",
	"album_nouveau" : "id=new-album",
	"album_input" : "id=albumName",
	"album_text_1" : "//span >> text=",
	"album_text_2" : "//span >> text=",
	"album" : {
		"album_menu" : "id=dropdownManual >> nth=0",
		"menu_supprimer" : "id=delete-album >> nth=0",
		"album_photo_supprimer" : "id=delete-memory",
		"album_photo_deplacer" : "id=move-memory",
		"supprimer" : "//button >> 'Supprimer'",
		"annuler" : "//button >> 'Annuler'",
		"album_renommer" : "id=rename-album",
		"album_nouveau" : "//a[contains(text(),'999')]",
		"album_ajouter" : "id=upload-memory",
		"album_upload" : "id=btn-upload",
		"album_fichiers_importer" : "id=fileDropRef",
		"album_annuler" : "id=btn-cancel",
		"album_importer" : "id=btn-submit",
		"album_supprimer" : "//button[contains(text(),'Supprimer')]",
		"album_name_input" : "id=albumName",
		"album_date_input" : "id=dateRange",
		"album_lieu_input" : "id=lieuSouvenir",
		"album_description_input" : "id=description",
		"lien_retour" : "id=memories-albums",
	},
	"photo" : {
		"photo_menu" : "id=dropdownManual >> nth=0",
		"photo_view" : "//div >> span >> '1 souvenir'",
		"photo_1" : "//div >> img[alt='Empty album'] >> nth=0",
		"photo_nom_input" : "id=souvenirName",
		"photo_lieu_input" : "id=lieuSouvenir",
		"photo_description_input" : "id=description",
		"photo_date_input" : "id=dateRange",
		"photo_telecharger" : "//button >> span >> 'Télécharger'",
		"photo_remplacer" : "//button >> span >> 'Remplacer'",
		"photo_supprimer" : "//button >> span >> 'Supprimer'",
		"photo_modifier" : "//button >> span >> 'Modifier'",
		"photo_place_input" : "id=souvenirPlace",
		"photo_desc_input" : "id=input-description",
		"photo_annuler" : "id=cancel-update-memory",
		"photo_enregistrer" : "id=save-memory",
		"photo_deplacer" : "id=move-memory",
		"photo_select_album" : "//label[@class='card album-card p-3']//span[contains(text(),'1 souvenir')]",
		"photo_deplacer_confirmer" : "id=btn-submit",
	},
    },
}

spinner = {
    "legacy" : "id=legacy >>> //div[@class='popupContent']",
    "angular" : "//app-jdc-spinner",
}

habitudes_vie = {
    "elements": {
        # "caractere_enfant_section": "id=caratereChildSection",
        # "caractere_enfant_titre": "id=caratereChildTitle",
        "peurs": "id=peursValue",
        "situations_problematiques": "id=situationsProblematiqueValue",
        "situations_apaisantes": "id=situationsApaisantesValue",
        "comportement_autres": "id=comportementAvecLesAutresValue",
        "communication_autres": "id=communicationAvecLesAutresValue",

        # "sommeil_section": "id=sleepSection",
        # "sommeil_titre": "id=sleepTitle",
        # "rituel_eveil": "id=morningRitualValue",
        # "rituel_coucher": "id=bedTimeRitualValue",

        # "hygiene_section": "id=hygieneSection",
        # "hygiene_titre": "id=hygieneTitle",
        # "enuresie": "id=enuresisValue",
        # "encopresie": "id=encopresisValue",
        # "autonomie_toilette": "id=bodyCareValue",
        # "autres_precisions_hygiene": "id=otherHygieneValue",

        # "repas_section": "id=mealSection",
        # "repas_titre": "id=mealTitle",
        # "regime_alimentaire": "id=dietValue",
        # "petit_dejeuner": "id=breakfastValue",
        # "dejeuner": "id=lunchValue",
        # "gouter": "id=snackValue",
        # "diner": "id=dinnerValue",

        # "haut_de_page": "id=backToTopBtn"
    }
}

# >> 'xpath' puis 'css selector' ou 'id' puis 'text' par exemple, si iframe mettre son ID ensuite >>> pour l'objet
# "//div[3]/div[1]/div[3]/button[1] >> [tagName='button']", '''

habitudes_vie_locators = {
    "elements": {
        # Section Caractère
        "peurs": "id=peursValue >> text=",
        "situations_problematiques": "id=situationsProblematiqueValue >> text=",
        "situations_apaisantes": "id=situationsApaisantesValue >> text=",
        "comportement_autres": "id=comportementAvecLesAutresValue >> text=",
        "communication_autres": "id=communicationAvecLesAutresValue >> text=",

        # Section Sommeil
        "rituel_eveil": "id=morningRitualValue >> text=",
        "rituel_coucher": "id=bedTimeRitualValue >> text=",

        # Section Hygiène
        "enuresie": "id=enuresisValue >> text=",
        "encopresie": "id=encopresisValue >> text=",
        "autonomie_toilette": "id=bodyCareValue >> text=",
        "autres_precisions_hygiene": "id=otherHygieneValue >> text=",

        # Section Repas
        "regime_alimentaire": "id=dietValue >> text=",
        "petit_dejeuner": "id=breakfastValue >> text=",
        "dejeuner": "id=lunchValue >> text=",
        "gouter": "id=snackValue >> text=",
        "diner": "id=dinnerValue >> text=",
    }
}


popup_ajouter_evenement = {
    "elements": {
    "title": "id=modal-title",
    "nom_evenement_label": "id=event-name-label",
    "nom_evenement_error": "id=event-name-invalid-required",
    "categorie_label": "id=event-categorie-label",
    "categorie_error": "id=event-category-invalid-required >> text=",
    "date_debut_label": "id=event-start-date-label",
    "date_debut_error": "id=event-start-date-invalid-required >> text=",
    "date_fin_label": "id=event-end-date-label",
    "date_fin_error": "id=event-end-date-invalid-required >> text=",
    "journee_entiere_label": "id=event-all-day-label",
    "lieu_label": "id=event-location-label",
    "lien_url_label": "id=event-url-label",
    "participants_label": "id=event-attendee-label",
    "description_label": "id=event-description-label",
    "boutons_annuler": "id=btn-close",
    "boutons_enregistrer": "id=btn-save-error",
    "error_message": "id=form-error-not-complete"
    },
}

popup_remplir_evenement = {
    "elements": {
    "nom_evenement_input": "id=event-name >> text=",
    "select_categorie": "id=event-categorie",
    "lieu_input": "id=event-location >> text=",
    "lien_url_input": "id=event-url >> text=",
    "participants_input": "(//input[@role='combobox'])[1]",
    "description_input": "id=event-description >> text=",
    "radio_journee_entiere_radio_non": "id=alldayNon",
    },
    "time":{
    "date_debut_date_picker": "id=dateRange",
    "date_fin_date_picker": "xpath=(//input[@id='dateRange'])[2]",
    "radio_journee_entiere_radio_oui": "id=alldayOui",
    "radio_journee_entiere_radio_non": "id=alldayNon",
	},
    "boutons": {
        "annuler": "id=btn-close",
        "enregistrer": "id=btn-save-error",
	}
}
popup_evenement_details = {
    "elements": {
        "titre": "id=popup-title",
        "type_evenement": "id=badge-event",
        "calendrier": "id=date-calendar",
        "location": "id=location",
        "participants": "id=attendee-0",
        "lien": "id=link",
        "description": "id=description",
        "bouton_fermer": "id=close-btn",
        "bouton_supprimer": "id=delete-btn",
        "bouton_confirmer": "id=delete-event-btn",
    }
}
