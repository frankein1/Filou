// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

// toast-container.component.ts
import { Component, TemplateRef } from '@angular/core';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-toast-container',
  templateUrl: './toast-container.component.html',
})
export class ToastContainerComponent {
  constructor(public toastService: ToastService) {
    
  }

  isTemplate(toast) {
    return toast.textOrTpl instanceof TemplateRef;
  }
}
