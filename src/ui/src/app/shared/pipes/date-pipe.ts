// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Pipe, PipeTransform } from '@angular/core';
import { format, parseISO } from 'date-fns';
import { fr } from 'date-fns/locale'; // Import du locale français (facultatif)

@Pipe({
  name: 'date_custom'
})
export class DateCustomPipe implements PipeTransform {

  transform(value: string): string {
    if (!value) return ' - ';
    try {
      const date = parseISO(value); 
      return format(date, 'dd/MM/yyyy', { locale: fr }); 
    } catch (error) {
      console.error('Erreur de formatage de la date :', error);
      return value; 
    }
  }

}
