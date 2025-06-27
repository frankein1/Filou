# SPDX-FileCopyrightText: 2025 La Manufacture
# SPDX-FileContributor: La Manufacture
#
# SPDX-License-Identifier: AGPL-3.0-only

import csv
import random
import string
import re
import difflib
import os
import json
import zipfile
from datetime import datetime

EMAIL_MAPPING = {}
EMAIL_CONFIG = {
    'prefix': 'auto',
    'departement': '88',
    'pattern': '{prefix}_{departement}.{username}@{domaine}'
}

def configurer_pattern_email(prefix='auto', departement='88', pattern=None):
    """Configure le pattern pour la génération d'emails."""
    global EMAIL_CONFIG
    EMAIL_CONFIG['prefix'] = prefix
    EMAIL_CONFIG['departement'] = str(departement)
    if pattern:
        EMAIL_CONFIG['pattern'] = pattern
    return EMAIL_CONFIG

def remplacer_prefixe_email(email_original):
    """Ajoute le préfixe AVANT le username complet."""
    match = re.match(r'([^@]+)@(.+)', email_original)
    if not match:
        return email_original

    username, domain = match.groups()

    # Nouveau pattern : prefix_departement.username@domain
    nouveau_email = f"{EMAIL_CONFIG['prefix']}_{EMAIL_CONFIG['departement']}.{username}@{domain}"

    return nouveau_email

def generer_prefixe_random(min_length=3, max_length=6):
    """Génère un préfixe aléatoire pour les adresses email."""
    length = random.randint(min_length, max_length)
    return ''.join(random.choice(string.ascii_lowercase) for _ in range(length))

def remplacer_emails_dans_csv(fichier_entree, fichier_sortie, emails_a_modifier=None):
    """Remplace les emails dans un fichier CSV selon le pattern configuré.

    Args:
        fichier_entree: Fichier CSV source
        fichier_sortie: Fichier CSV de destination
        emails_a_modifier: Liste des domaines d'emails à modifier (ex: ['@referent.com', '@test.com'])
                          Si None, modifie tous les emails
    """
    global EMAIL_MAPPING
    local_mapping = {}

    try:
        with open(fichier_entree, 'r', encoding='utf-8') as infile:
            reader = csv.reader(infile, delimiter=';')
            header = next(reader)
            rows = list(reader)

        email_index = header.index('email') if 'email' in header else -1
        if email_index == -1:
            return {"error": "Colonne 'email' non trouvée"}

        id_index = header.index('id_externe') if 'id_externe' in header else -1
        identifiant_index = header.index('identifiant_pro') if 'identifiant_pro' in header else -1
        nom_index = header.index('nom') if 'nom' in header else -1
        prenom_index = header.index('prenom') if 'prenom' in header else -1

        robot_dict = {}

        for row in rows:
            if len(row) > email_index and row[email_index]:
                ancien_email = row[email_index]

                # Vérifier si on doit modifier cet email
                doit_modifier = True
                if emails_a_modifier:
                    doit_modifier = any(domaine in ancien_email for domaine in emails_a_modifier)

                if doit_modifier:
                    nouvel_email = remplacer_prefixe_email(ancien_email)
                    row[email_index] = nouvel_email
                    local_mapping[ancien_email] = nouvel_email

                    # Créer les clés pour Robot Framework
                    if id_index >= 0 and len(row) > id_index and row[id_index]:
                        robot_dict[f"EMAIL_ID_{row[id_index]}"] = nouvel_email

                    if identifiant_index >= 0 and len(row) > identifiant_index and row[identifiant_index]:
                        robot_dict[f"EMAIL_PRO_{row[identifiant_index]}"] = nouvel_email

                    if nom_index >= 0 and prenom_index >= 0:
                        nom = row[nom_index] if len(row) > nom_index else ""
                        prenom = row[prenom_index] if len(row) > prenom_index else ""
                        if nom and prenom:
                            robot_dict[f"EMAIL_{prenom}_{nom}".upper()] = nouvel_email

                    email_key = ancien_email.replace("@", "_at_").replace(".", "_dot_")
                    robot_dict[f"EMAIL_{email_key}"] = nouvel_email

        os.makedirs(os.path.dirname(fichier_sortie) or '.', exist_ok=True)

        with open(fichier_sortie, 'w', encoding='utf-8', newline='') as outfile:
            writer = csv.writer(outfile, delimiter=';')
            writer.writerow(header)
            writer.writerows(rows)

        EMAIL_MAPPING.update(local_mapping)
        return robot_dict

    except Exception as e:
        return {"error": f"Erreur lors du remplacement des emails: {str(e)}"}

def update_robot_dictionaries(robot_input, output_path=None, overwrite=False, debug=False):
    """Met à jour les dictionnaires Robot Framework avec les emails du mapping."""
    import glob

    global EMAIL_MAPPING
    if not EMAIL_MAPPING:
        raise ValueError("Exécutez d'abord remplacer_emails_dans_csv pour créer le mapping d'emails")

    if debug:
        print(f"Email mapping contient {len(EMAIL_MAPPING)} entrées")

    # Collecte des fichiers
    robot_files = []

    # Gérer le cas où robot_input est une liste
    if isinstance(robot_input, list):
        robot_files = robot_input
    elif os.path.isdir(robot_input):
        robot_files = glob.glob(os.path.join(robot_input, "**/*.robot"), recursive=True)
    else:
        robot_files = [robot_input]

    # Déterminer les fichiers de sortie
    if overwrite:
        output_files = robot_files
    else:
        output_files = []
        for robot_file in robot_files:
            if output_path and os.path.isdir(output_path):
                output_files.append(os.path.join(output_path, os.path.basename(robot_file)))
            elif output_path is None:
                dir_name = os.path.dirname(robot_file)
                base_name = os.path.basename(robot_file)
                name, ext = os.path.splitext(base_name)
                output_files.append(os.path.join(dir_name, f"{name}_updated{ext}"))
            else:
                # Si output_path est un fichier spécifique
                if len(robot_files) == 1:
                    output_files.append(output_path)
                else:
                    # Si plusieurs fichiers mais output_path n'est pas un répertoire
                    os.makedirs(output_path, exist_ok=True)
                    output_files.append(os.path.join(output_path, os.path.basename(robot_file)))

    resultats = []
    processed_count = 0

    # Trier les emails par longueur (les plus longs d'abord)
    sorted_emails = sorted(EMAIL_MAPPING.keys(), key=len, reverse=True)

    for robot_file, output_file in zip(robot_files, output_files):
        try:
            if not os.path.isfile(robot_file):
                resultats.append(f"Fichier non trouvé: {robot_file}")
                continue

            if not robot_file.lower().endswith('.robot'):
                resultats.append(f"Ignoré (pas un fichier .robot): {robot_file}")
                continue

            os.makedirs(os.path.dirname(output_file) or '.', exist_ok=True)

            with open(robot_file, 'r', encoding='utf-8') as f:
                content = f.read()

            original_content = content

            # Remplacer tous les emails du mapping
            for old_email in sorted_emails:
                new_email = EMAIL_MAPPING[old_email]
                if old_email in content:
                    content = content.replace(old_email, new_email)
                    if debug:
                        print(f"Remplacé: {old_email} -> {new_email}")

            if content != original_content:
                with open(output_file, 'w', encoding='utf-8') as f:
                    f.write(content)
                resultats.append(f"✓ Mis à jour: {output_file}")
                processed_count += 1
            else:
                resultats.append(f"- Aucun changement: {robot_file}")

        except Exception as e:
            resultats.append(f"❌ Erreur pour {robot_file}: {str(e)}")

    summary = f"\nRésumé: {processed_count}/{len(robot_files)} fichiers mis à jour avec succès."
    resultats.append(summary)

    return "\n".join(resultats)

# Reste du code inchangé...
def sauvegarder_mapping_emails(chemin_fichier="mapping_emails.json"):
    """Sauvegarde le dictionnaire de mapping d'emails dans un fichier JSON."""
    global EMAIL_MAPPING

    os.makedirs(os.path.dirname(chemin_fichier) or '.', exist_ok=True)

    with open(chemin_fichier, 'w', encoding='utf-8') as f:
        json.dump(EMAIL_MAPPING, f, ensure_ascii=False, indent=2)

    return f"Mapping d'emails sauvegardé dans {chemin_fichier} ({len(EMAIL_MAPPING)} entrées)"

def charger_mapping_emails(chemin_fichier="mapping_emails.json", reinitialiser=False):
    """Charge le dictionnaire de mapping d'emails depuis un fichier JSON."""
    global EMAIL_MAPPING

    if reinitialiser:
        EMAIL_MAPPING = {}

    if os.path.exists(chemin_fichier):
        try:
            with open(chemin_fichier, 'r', encoding='utf-8') as f:
                mapping_charge = json.load(f)
                EMAIL_MAPPING.update(mapping_charge)
            return f"Chargé {len(mapping_charge)} mappings d'emails depuis {chemin_fichier}"
        except Exception as e:
            return f"Erreur lors du chargement: {str(e)}"
    else:
        return f"Aucun fichier de mapping trouvé à {chemin_fichier}"

def zipper_fichiers(fichiers, fichier_destination):
    """Compresse plusieurs fichiers dans une archive zip."""
    resultat = {"status": "SUCCESS", "message": "", "zip_file": fichier_destination}

    try:
        # Vérifier que tous les fichiers existent
        fichiers_manquants = [f for f in fichiers if not os.path.exists(f)]
        if fichiers_manquants:
            return {
                "status": "ERROR", 
                "message": f"Fichiers non trouvés: {', '.join(fichiers_manquants)}"
            }

        # Créer le fichier zip
        with zipfile.ZipFile(fichier_destination, 'w', zipfile.ZIP_DEFLATED) as zipf:
            for fichier in fichiers:
                nom_fichier = os.path.basename(fichier)
                zipf.write(fichier, nom_fichier)
                resultat["message"] += f"Ajouté: {nom_fichier}\n"

        resultat["message"] += f"Archive créée: {fichier_destination}"
        return resultat

    except Exception as e:
        return {"status": "ERROR", "message": f"Erreur: {str(e)}"}

# Fonctions utilitaires pour traiter un workflow complet
def traiter_departement_complet(departement, prefix, csv_files, robot_files, output_dir, emails_cibles=None):
    """Traite un département complet : CSV + Robot + ZIP."""
    # Configurer le pattern
    configurer_pattern_email(prefix=prefix, departement=departement)

    # Créer le répertoire de sortie
    timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
    dept_output_dir = os.path.join(output_dir, f"dept_{departement}_{timestamp}")
    os.makedirs(dept_output_dir, exist_ok=True)

    resultats = {
        "departement": departement,
        "timestamp": timestamp,
        "csv_traites": [],
        "robot_mis_a_jour": [],
        "zip_cree": None,
        "mapping_sauve": None,
        "errors": []
    }

    # Traiter les CSV
    csv_output_files = []
    for csv_file in csv_files:
        if os.path.exists(csv_file):
            basename = os.path.basename(csv_file)
            name, ext = os.path.splitext(basename)
            # Remplacer 06 par le département
            name_dept = name.replace('06', str(departement))
            output_file = os.path.join(dept_output_dir, f"{name_dept}{ext}")

            result = remplacer_emails_dans_csv(csv_file, output_file, emails_cibles)

            if "error" not in result:
                csv_output_files.append(output_file)
                resultats["csv_traites"].append(output_file)
            else:
                resultats["errors"].append(f"CSV {csv_file}: {result['error']}")
        else:
            resultats["errors"].append(f"Fichier CSV non trouvé: {csv_file}")

    # Sauvegarder le mapping seulement si des CSV ont été traités
    if EMAIL_MAPPING:
        mapping_file = os.path.join(dept_output_dir, f"email_mapping_{departement}.json")
        resultats["mapping_sauve"] = sauvegarder_mapping_emails(mapping_file)

    # Mettre à jour les fichiers Robot seulement si le mapping existe
    if robot_files and EMAIL_MAPPING:
        robot_output_dir = os.path.join(dept_output_dir, "robot_updated")
        try:
            robot_result = update_robot_dictionaries(robot_files, robot_output_dir, overwrite=False)
            resultats["robot_mis_a_jour"] = robot_result
        except Exception as e:
            resultats["errors"].append(f"Erreur Robot: {str(e)}")

    # Créer le ZIP des CSV seulement s'il y a des fichiers
    if csv_output_files:
        zip_file = os.path.join(dept_output_dir, f"DEP{departement}_{timestamp}.zip")
        zip_result = zipper_fichiers(csv_output_files, zip_file)
        resultats["zip_cree"] = zip_result
    else:
        resultats["zip_cree"] = {"status": "ERROR", "message": "Aucun fichier CSV à zipper"}

    return resultats
