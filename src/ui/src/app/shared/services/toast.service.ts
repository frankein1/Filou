// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable, TemplateRef } from '@angular/core';

interface ToastOptions {
  classname?: string;
  delay?: number;
}

@Injectable({
  providedIn: 'root',
})
export class ToastService {
  toasts: { textOrTpl: string | TemplateRef<any>; options: ToastOptions }[] = [];
  
  show(textOrTpl: string | TemplateRef<any>, options: ToastOptions = {}) {
    this.toasts.push({ textOrTpl, options });
  }
  
  remove(toast) {
    this.toasts = this.toasts.filter(t => t !== toast);
  }

  success(message: string) {
    this.show(message, { classname: 'bg-success text-white', delay: 3000 });
  }

  error(message: string) {
    this.show(message, { classname: 'bg-danger text-light', delay: 3000 });
  }
}
