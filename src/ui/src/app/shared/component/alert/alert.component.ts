// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input, ViewChild } from "@angular/core";

@Component({
    selector: 'app-alert',
    templateUrl: './alert.component.html'
})
export class AlertComponent {
    @Input() type: string = 'success';
    message: string = '';
    isVisible: boolean = false;

    showAlert(type: string, message: string): void {
        this.type = type;
        this.message = message;
        this.isVisible = true;
    }

    closeAlert(): void {
        this.isVisible = false;
    }
}