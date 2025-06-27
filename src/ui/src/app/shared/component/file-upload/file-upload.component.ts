// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ElementRef, EventEmitter, Output, ViewChild } from "@angular/core";
import { DocumentService } from "src/app/shared/services/document.service";

@Component({
  selector: "app-file-upload",
  templateUrl: "./file-upload.component.html",
})
export class FileUploadComponent {

    @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;
    @Output("fileSelected") fileEmitter: EventEmitter<File> = new EventEmitter<File>();

    onFileSelected(event: Event): void {
        const input = event.target as HTMLInputElement;
        if (input?.files && input.files.length > 0) {
            const selectedFile = input.files[0];
            this.fileEmitter.emit(selectedFile);
        }
    }

    openUploadDialog(): void {
        this.fileInput.nativeElement.click();
    }
}
