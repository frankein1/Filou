// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import {NgForOf} from "@angular/common";

@Component({
  selector: 'app-horizontal-tab',
  standalone: true,
    imports: [
        NgForOf
    ],
  templateUrl: './horizontal-tab.component.html',
  styleUrl: './horizontal-tab.component.scss'
})
export class HorizontalTabComponent {

}
