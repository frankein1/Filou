// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input} from '@angular/core';
import {LinkLogo, LinkSize, LinkState, LinkType, LinkVariant} from "../../constants/link.enum";
import {TagLogo} from "../../constants/tag.enum";

@Component({
  selector: 'app-link',
  templateUrl: './link.component.html',
  styleUrl: './link.component.scss'
})
export class LinkComponent {
  //to navigate outside the app, use href
  @Input() href: string = null;
  //to navigate inside the app, use routerLink
  @Input() customRouterLink: string = null;

  @Input() text_to_show: string = null;
  @Input() type: LinkType = LinkType.LINK;

  @Input() variant: LinkVariant = LinkVariant.PRIMARY;
  @Input() size: LinkSize = LinkSize.MEDIUM;
  @Input() state: LinkState = LinkState.DEFAULT;
  @Input() leftLogo: LinkLogo = LinkLogo.NONE;
  @Input() rightLogo: LinkLogo = LinkLogo.NONE;
  @Input() externalLink: boolean = false;

  constructor() {}

  protected readonly LinkVariant = LinkVariant;

  getClassFromSize() {
    switch (this.size) {
      case LinkSize.SMALL:
        return 'small-link';
      case LinkSize.MEDIUM:
        return 'medium-link';
      case LinkSize.LARGE:
        return 'large-link';
      default:
        return 'link-medium';
    }
  }

  getClassFromVariant(){
    switch (this.variant) {
      case LinkVariant.PRIMARY:
        return 'primary-link';
      case LinkVariant.SECONDARY:
        return 'secondary-link';
      default:
        return 'primary-link';
    }
  }

  protected readonly TagLogo = TagLogo;
  protected readonly LinkLogo = LinkLogo;
  protected readonly LinkType = LinkType;
}
