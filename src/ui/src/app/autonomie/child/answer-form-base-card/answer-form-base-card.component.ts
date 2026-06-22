// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, Output} from '@angular/core';
import {FormLinkDto, UtilsCardDto} from "../../../shared/models/thematic-sheet-dto";
import {NgForOf} from "@angular/common";
import {TranslateService} from "@ngx-translate/core";
import {LinkType} from "../../../shared/constants/link.enum";

@Component({
  selector: 'app-answer-form-base-card',
  templateUrl: './answer-form-base-card.component.html',
  styleUrl: './answer-form-base-card.component.scss'
})
export class AnswerFormBaseCardComponent {

  @Input() card: UtilsCardDto;

  @Output() urlClicked = new EventEmitter<FormLinkDto>();

  constructor(
      private translate: TranslateService
  ) {
  }

    onUrlClicked(url: FormLinkDto) {
        this.urlClicked.emit(url);
    }

    protected readonly LinkType = LinkType;
}
