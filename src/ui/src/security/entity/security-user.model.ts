// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

/*istanbul ignore file*/
export class SecurityUser {
  idUser: string;
  nom: string;
  prenom: string;
  courriel: string;
  numeroTelephone: string;
  roles: string;
  permissions: string;

  constructor(
    nom: string,
    prenom: string,
    courriel: string,
    numeroTelephone: string,
    idUser: string) {
    this.nom = nom;
    this.prenom = prenom;
    this.courriel = courriel;
    this.numeroTelephone = numeroTelephone;
    this.idUser = idUser;
  }
}
