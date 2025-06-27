// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

interface Members {
    name: string;
    mobile: string;
    phone: string;
    email: string;
    fonction: string;
}

export interface Education {
    course: string;
    options: string[];
    cafeteriaDays: string;
    attendanceDays: string;
    etablissement: string;
    anneeScolaire: string;
    address: string;
    phone: string;
    linkPronote: string;
    members: Members[];   // Array of members
}