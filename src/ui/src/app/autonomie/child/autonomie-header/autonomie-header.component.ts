// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input} from '@angular/core';

@Component({
  selector: 'app-autonomie-header',
  templateUrl: './autonomie-header.component.html',
  styleUrl: './autonomie-header.component.scss'
})
export class AutonomieHeaderComponent {
  @Input() isImgBackground: boolean = true;
}
