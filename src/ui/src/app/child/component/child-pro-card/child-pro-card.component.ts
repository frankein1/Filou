// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, Output} from '@angular/core';
import {EnumVaultCreationStatus, EnumVaultTransferStatus} from "../../../shared/constants/vaults-enums";
import {AuthentificationService} from "../../../shared";
import {ToastService} from "../../../shared/services/toast.service";
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {ChildResponsiveService} from "../../service/child-responsive.service";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import {TagColor, TagLogo, TagSize} from "../../../shared/constants/tag.enum";
import {TagComponent} from "../../../shared/component/tag/tag.component";
import {LinkComponent} from "../../../shared/component/link/link.component";
import {LinkLogo, LinkSize, LinkVariant} from "../../../shared/constants/link.enum";
import {ChildReferent} from "../../dto/referent.interface";
import { Child } from 'src/app/shared/models/user';
import { Family } from 'src/app/profile/dto/identity.interface';

@Component({
  selector: 'app-child-pro-card',
  templateUrl: './child-pro-card.component.html',
  styleUrl: './child-pro-card.component.scss'
})
export class ChildProCardComponent {
    @Input() child: ChildReferent;
    @Input() canShowCreateVault: boolean;
    @Input() canShowVaultInformations: boolean;

    @Output() createVaultEmitter: EventEmitter<ChildReferent> = new EventEmitter();
    @Output() createChildEmitter: EventEmitter<ChildReferent> = new EventEmitter();
    @Output() selectChildEmitter: EventEmitter<ChildReferent> = new EventEmitter();
    @Output() selectFamilyEmitter: EventEmitter<Family> = new EventEmitter();
    @Output() createFamilyEmitter: EventEmitter<Family> = new EventEmitter();

    constructor(
        private authentificationService: AuthentificationService,
        private toastService: ToastService,
        private modalService: NgbModal,
        private childResponsiveService: ChildResponsiveService
    ) {
    }

    getVaultCreationStatusLabel() {
        switch (this.child.vaultCreationStatus) {
            case EnumVaultCreationStatus.VAULT_CREATED:
                return 'Coffre-fort sécurisé créé';
            case EnumVaultCreationStatus.VAULT_NOT_CREATED:
                return 'Coffre-fort sécurisé non créé';
            default:
                return '';
        }
    }

    getVaultCreationStatusIcon() {
        switch (this.child.vaultCreationStatus) {
            case EnumVaultCreationStatus.VAULT_CREATED:
                return 'vault_creation_complete.svg';
            case EnumVaultCreationStatus.VAULT_NOT_CREATED:
                return 'vault_creation_not_created.svg';
            default:
                return '';
        }
    }

    getVaultTransferStatusLabel(): string {
        const vaultTransferStatus = this.child.vaultTransferStatus;
        const vaultCreationStatus = this.child.vaultCreationStatus;

        if(this.hasPermission("VAULT_EDIT") &&
            vaultTransferStatus === EnumVaultTransferStatus.NOT_INITIALIZED &&
            vaultCreationStatus === EnumVaultCreationStatus.VAULT_NOT_CREATED)
        {
            return 'Vous devez d\'abord créer le coffre-fort sécurisé';
        }
        switch (vaultTransferStatus) {
            case EnumVaultTransferStatus.NOT_INITIALIZED:
                return 'Transfert non initialisé';
            case EnumVaultTransferStatus.COMPLETED:
                return 'Transfert terminé';
            case EnumVaultTransferStatus.PENDING:
                return 'Transfert en attente';
            case EnumVaultTransferStatus.ERROR_GENERAL:
                return 'Erreur lors du transfert';
            case EnumVaultTransferStatus.ERROR_QUOTA_EXCEEDED:
                return 'Erreur lors du transfert : quota dépassé';
            case EnumVaultTransferStatus.PROCESSING:
                return 'Transfert en cours';
            default:
                return '';
        }
    }

    openCreateVaultModal(){
        this.createVaultEmitter.emit(this.child);
    }

    openCreateChildUserModal(){
        this.createChildEmitter.emit(this.child);
    }

    onOpenCreateFamilyUserModal(family: Family) {
        this.createFamilyEmitter.emit(family);
    }

    selectChild() {
        this.selectChildEmitter.emit(this.child);
    }

    getVaultTransferStatusIcon() {
        switch (this.child.vaultTransferStatus) {
            case EnumVaultTransferStatus.COMPLETED:
                return 'vault_transfer_complete.svg';
            case EnumVaultTransferStatus.PENDING:
                return 'vault_transfer_pending.svg';
            case EnumVaultTransferStatus.ERROR_GENERAL:
                return 'vault_transfer_error.svg';
            case EnumVaultTransferStatus.ERROR_QUOTA_EXCEEDED:
                return 'vault_transfer_error.svg';
            case EnumVaultTransferStatus.PROCESSING:
                return 'vault_transfer_processing.svg';
            default:
                return '';
        }
    }

    getTruncatedSiblings(siblingsNames: string): string {
       return this.childResponsiveService.getTruncatedSiblings(siblingsNames);
    }

    hasMoreSiblings(siblingsNames: string): boolean {
        return this.childResponsiveService.hasMoreSiblings(siblingsNames);
    }

    toggleCollapse(child: any): void {
        child.collapsed = !child.collapsed;
    }

    additionalSiblings(siblingsNames: string): number {
        return this.childResponsiveService.additionalSiblings(siblingsNames);
    }

    hasPermission(permission: string): boolean {
        return this.authentificationService.userHasPermission(permission);
    }

}
