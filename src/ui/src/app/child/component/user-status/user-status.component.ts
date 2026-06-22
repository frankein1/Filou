// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, EventEmitter, Input, Output } from "@angular/core";
import { AuthentificationService } from "../../../shared";
import { Family } from "src/app/profile/dto/identity.interface";
import { ChildReferent } from "src/app/child/dto/referent.interface";
import { TagColor, TagLogo, TagSize } from "src/app/shared/constants/tag.enum";
import {
  LinkLogo,
  LinkSize,
  LinkVariant,
} from "src/app/shared/constants/link.enum";

@Component({
  selector: "app-user-status",
  templateUrl: "./user-status.component.html",
  styleUrl: "./user-status.component.scss",
})
export class UserStatusComponent {
  @Input() family?: Family;
  @Input() child?: ChildReferent;
  @Input() displayName: boolean = true;
  @Input() displayEmail: boolean = true;

  @Output() createUserAccountEmitter: EventEmitter<Family | ChildReferent> =
    new EventEmitter();

  constructor(private authentificationService: AuthentificationService) {}

  hasPermissionToCreate(): boolean {
    if (this.family) {
      return this.authentificationService.userHasPermission("PARENT_CREATE") && this.family.parentalAuthority;
    } 
    if (this.child) {
      return this.authentificationService.userHasPermission("CHILD_CREATE");
    }
    return false;
  }

  get name(): string {
    if (this.family) {
      return this.family.person.firstAndLastName;
    }
    if (this.child) {
      return `${this.child.firstName} ${this.child.lastName}`;
    }
    return "";
  }

  get email(): string {
    if (this.family) {
      return this.family.user?.person?.email || "";
    }
    if (this.child) {
      return this.child.emailUser || "";
    }
    return "";
  }

  get cguValidated(): boolean {
    if (this.family) {
      return !!this.family.user?.cguValidationDate;
    }
    if (this.child) {
      return this.child.hasAcceptedTermsOfUse;
    }
    return false;
  }

  get userExists(): boolean {
    if (this.family) {
      return !!this.family.user;
    }
    if (this.child) {
      return this.child.userExists;
    }
    return false;
  }

  get entityId(): number {
    if (this.family) {
      return this.family.idFamily;
    }
    if (this.child) {
      return this.child.childId;
    }
    return 0;
  }

  openCreateFamilyUserModal() {
    if (this.family) {
      this.createUserAccountEmitter.emit(this.family);
    } else if (this.child) {
      this.createUserAccountEmitter.emit(this.child);
    }
  }

  protected readonly TagSize = TagSize;
  protected readonly TagColor = TagColor;
  protected readonly TagLogo = TagLogo;
  protected readonly LinkSize = LinkSize;
  protected readonly LinkVariant = LinkVariant;
  protected readonly LinkLogo = LinkLogo;
}
