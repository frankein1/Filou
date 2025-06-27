# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

*** Variables ***


# Textes à vérifier dans l'interface
&{TC_popup_ajouter_evenement_labels2}
...    title=Ajouter un évènement
...    nom_evenement_label=Nom de l'événement . obligatoire
...    categorie_label=Catégorie .obligatoire
...    date_debut_label=Date de début . obligatoire
...    date_fin_label=Date de fin . obligatoire
...    journee_entiere_label=Journée entière ?
...    lieu_label=Lieu
...    lien_url_label=Lien URL
...    participants_label=Participants
...    description_label=Description
...    boutons_annuler=Annuler
...    boutons_enregistrer=Enregistrer
...    nom_evenement_error=L'intitulé est obligatoire.
...    categorie_error=La catégorie est obligatoire
...    date_debut_error=La date de début est obligatoire
...    date_fin_error=La date de fin est obligatoire
...    error_message=Enregistrement indisponible - Veuillez remplir tous les champs


&{TC1_popup_ajouter_evenement_donnees_mixte}
...    nom_evenement_input=Rendez-vous médical
...    select_categorie=HEALTH
...    lieu_input=Hôpital Saint-Antoine
...    lien_url_input=https://example.com/meeting
...    description_input=Consultation annuelle avec le médecin traitant
...    participants_input=Chloé Dupuis
...    radio_journee_entiere_radio_non=True

# Options de catégorie disponibles
@{TC_popup_ajouter_evenement_categories}
...    Santé
...    Visite
...    ASE
...    Administratif
...    Scolarité
...    Autre

&{POPUP_EVENEMENT_INFORMATIONS}
...    titre=Rendez-Vous Médical
...    calendrier=De 2023-10-09 à 2023-10-09
...    type_evenement=Santé
...    location=Hôpital Saint-Antoine
...    lien=https://example.com/meeting
...    description=Consultation annuelle avec le médecin traitant
...    participants=Chloé Dupuis
