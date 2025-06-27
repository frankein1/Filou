// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input} from '@angular/core';
import {StepIntro} from "../entity/stepintro";

@Component({
  selector: 'app-answer-form-intro-card',
  templateUrl: './answer-form-intro-card.component.html',
  styleUrl: './answer-form-intro-card.component.scss'
})
export class AnswerFormIntroCardComponent {
  @Input() step: StepIntro;
  @Input() index: number;
  @Input() motif: string;
}
