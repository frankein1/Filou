// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Directive, HostListener, Input } from '@angular/core';
import { MatomoService } from '../services/matomo.service';

@Directive({
  selector: '[appTrackClick]'
})
export class TrackClickDirective {
  @Input() appTrackClick: string;

  constructor(private matomoService: MatomoService) {}

  @HostListener('click', ['$event'])
  onClick(event: MouseEvent): void {
    const title = this.appTrackClick || (event.target as HTMLElement).textContent?.trim() || 'Lien cliqué';
    this.matomoService.trackPage(title);
  }
}
