// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, Output} from '@angular/core';
import {LinkComponent} from "../../../shared/component/link/link.component";
import {NgClass, NgIf} from "@angular/common";
import {TagComponent} from "../../../shared/component/tag/tag.component";
import {LinkLogo, LinkSize, LinkVariant} from "../../../shared/constants/link.enum";
import {TagColor, TagLogo, TagSize} from "../../../shared/constants/tag.enum";
import {FamilyAssistEduc} from "../../dto/familyAssistEduc.interface";
import {ChildResponsiveService} from "../../service/child-responsive.service";
import {AuthentificationService} from "../../../shared";

@Component({
  selector: 'app-family-card',
 
  templateUrl: './family-card.component.html',
  styleUrl: './family-card.component.scss'
})
export class FamilyCardComponent {
    @Input() familyElement: FamilyAssistEduc;

    @Output() createUserSignal = new EventEmitter<FamilyAssistEduc>();
    @Output() selectChildSignal = new EventEmitter<FamilyAssistEduc>();

    constructor(
        private childResponsiveService: ChildResponsiveService,
        private authentificationService: AuthentificationService
    ) {
    }

    isCollapsed = true;

    selectChild(){
        this.selectChildSignal.emit(this.familyElement);
    }

    openCreateUserModal(){
        this.createUserSignal.emit(this.familyElement);
    }

    hasPermission(permission: string): boolean {
        return this.authentificationService.userHasPermission(permission);
    }

    hasMoreSiblings(siblingsNames: string): boolean {
        return this.childResponsiveService.hasMoreSiblings(siblingsNames);
    }

    additionalSiblings(siblingsNames: string): number {
        return this.childResponsiveService.additionalSiblings(siblingsNames);
    }

    protected readonly LinkSize = LinkSize;
    protected readonly LinkVariant = LinkVariant;
    protected readonly LinkLogo = LinkLogo;
    protected readonly TagSize = TagSize;
    protected readonly TagLogo = TagLogo;
    protected readonly TagColor = TagColor;
}
