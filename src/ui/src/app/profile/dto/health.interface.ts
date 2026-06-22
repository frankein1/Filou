// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only


export interface PrimaryDoctor {
  name: string;
  mobile: string;
}


export interface MedicalFollowUps {
  name: string;
  mobile: string;
  suivi: string;
}

export interface Health {
  mdphNotification: string;
  referent: string;
  allergies: string[];
  operations: string[];
  appareillages: string[];
  primaryDoctor: PrimaryDoctor;
  medicalFollowUps: MedicalFollowUps[];
  lastEdit?: string;
}