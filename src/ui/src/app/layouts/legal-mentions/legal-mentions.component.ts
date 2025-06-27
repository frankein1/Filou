// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { UtilsService } from 'src/app/shared';
import { DisplayService } from '../services/display.service';

@Component({
  selector: 'app-legal-mentions',
  templateUrl: './legal-mentions.component.html',
  styleUrl: './legal-mentions.component.scss'
})
export class LegalMentionsComponent implements OnInit{

  lienFichesPratiques: string;
  constructor(private headerService: DisplayService, private utilsService: UtilsService) { }

  ngOnInit() {
    this.headerService.configureDisplay('layout.mentionsLegales.title', undefined, false);
    this.lienFichesPratiques = (this.utilsService.fichePratiques) ? this.utilsService.fichePratiques : '';
    
  }

}
