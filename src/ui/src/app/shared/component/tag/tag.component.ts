// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input} from '@angular/core';
import {TagColor, TagLogo, TagSize} from "../../constants/tag.enum";

@Component({
  selector: 'app-tag',
  templateUrl: './tag.component.html',
  styleUrl: './tag.component.scss'
})
export class TagComponent {
  @Input() color: TagColor;
  @Input() size: TagSize = TagSize.MEDIUM;
  @Input() text: string;
  @Input() logo: TagLogo = TagLogo.NONE;

  get tagClasses(): string {
    const colorClass = this.color ? `tag-${this.color}` : '';
    const sizeClass = this.size ? `tag-${this.size}` : '';
    return colorClass + ' ' + sizeClass;
  }

  get textClasses(): string {
    if(this.size === TagSize.SMALL) {
     return 'font-monoline-small';
    }
    else{
      return 'font-monoline-large';
    }
  }

  protected readonly TagLogo = TagLogo;
}
