// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";

@Injectable({
    providedIn: 'root'
})
export class ChildResponsiveService {
    // Fonction pour obtenir la longueur dynamique en fonction de la largeur de l'écran
    getResponsiveCharLimit(): number {
        const screenWidth = window.innerWidth;

        // Small and Medium screen sizes
        if (screenWidth < 576) return 120;   // Small screen size
        if (screenWidth < 768) return 145;   // Medium screen size

        // Fixed character limits for screens <= 1440px and >= 1900px
        if (screenWidth >= 2200) return Infinity; // Display all text for screens >= 2200px
        if (screenWidth >= 1900) return 143; // Limit for large screens 1900px up to < 2200px

        // Responsive reduction for screens between 1440px and 1900px
        if (screenWidth <= 1900 && screenWidth >= 1440) {
            const reduction = Math.floor((1900 - screenWidth) / 11);
            return Math.max(0, 140 - reduction);
        }
        // Responsive reduction for screens <= 1440px
        else if (screenWidth < 1440) {
            const reduction = Math.floor((1440 - screenWidth) / 10);
            return Math.max(0, 115 - reduction);
        }
    }

    getTruncatedSiblings(siblingsNames: string): string {
        const charLimit = this.getResponsiveCharLimit();
        return siblingsNames.length > charLimit
            ? siblingsNames.slice(0, charLimit) + '...'
            : siblingsNames;
    }

    hasMoreSiblings(siblingsNames: string): boolean {
        const charLimit = this.getResponsiveCharLimit();
        return siblingsNames.length > charLimit;
    }

    additionalSiblings(siblingsNames: string): number {
        const nameArray = siblingsNames.split(',');
        const visibleNames = this.getTruncatedSiblings(siblingsNames).split(',').length;
        return nameArray.length - visibleNames;
    }
}