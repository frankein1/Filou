// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {
  Component,
  ElementRef,
  EventEmitter,
  Input,
  Output,
  ViewChild,
} from "@angular/core";
import { DocumentService } from "src/app/shared/services/document.service";
import { FileUploadDto } from "../../models/file-upload-dto";
import { UtilsService } from "../../services/utils.service";

@Component({
  selector: "app-multiple-files-upload",
  templateUrl: "./multiple-files-upload.component.html",
  styleUrls: ["./multiple-files-upload.component.scss"],
})
export class MultipleFilesUploadComponent {
  static MAX_FILE_SIZE_MB = 20;
  static NB_MAX_FILE = 10;
  static FORBIDDEN_CHARACTERS = ["/", "<", ">", ":", '"', "\\", "|", "?", "*", "%"];

  files: FileUploadDto[] = [];
  @Input() disabled = false;
  @Input() allowedExtensions;
  @Output() onFilesChange = new EventEmitter<FileUploadDto[]>();
  @Output() onError = new EventEmitter<string>();

  allowedExtensionsFinal: string;
  constructor(
    private documentService: DocumentService,
  ) {}

  ngOnInit() {
    this.buildallowedExtensions();
  }

  buildallowedExtensions() {
    this.allowedExtensionsFinal = this.allowedExtensions
    .map((ext) => '.'+ext.toUpperCase())
    .join(", ");
  }

  onFileDropped($event: Array<File>) {
    this.newFilesToUpload($event);
  }

  onFileBrowsed(files: Array<File>) {
    this.newFilesToUpload(files);
  }

  deleteFile(index: number) {
    if (!this.disabled) {
      this.files.splice(index, 1);
      this.onFilesChange.emit(this.files);
    }
  }

  iconType(file: FileUploadDto) : string{
    if (UtilsService.getFileExtension(file.name) === "pdf") {
      return "icon-pdf";
    }
    return "icon-picture";
  }

  async newFilesToUpload(uploadedFiles: Array<File>) {
    for (const uploadedFile of uploadedFiles) {
      if (!this.isFileValid(uploadedFile)) {
        continue;
      }
      const fileUpload = new FileUploadDto(uploadedFile.name, false);
      const date = await this.documentService.extractMetadata(uploadedFile);
      fileUpload.souvenirOriginalDate = date;
      fileUpload.content = uploadedFile;
      this.files.push(fileUpload);
    }
    this.onFilesChange.emit(this.files);
  }

  formatBytes(bytes : number, decimals : number = 2) {
    if (!bytes || bytes === 0) {
      return "0 Octets";
    }
    const k = 1024;
    const dm = decimals <= 0 ? 0 : decimals || 2;
    const sizes = ["Octets", "Ko", "Mo", "Go"];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + " " + sizes[i];
  }

  getFileSizeMb(blob: Blob) {
    return blob.size / (1024 * 1024);
  }

  isFileValid(file: File): boolean {
    if (this.getFileSizeMb(file) > MultipleFilesUploadComponent.MAX_FILE_SIZE_MB) {
      this.onError.emit(`Impossible d'ajouter le fichier ${file.name} sa taille dépasse la limite de
            ${MultipleFilesUploadComponent.MAX_FILE_SIZE_MB} Mo`);
      return false;
    }
    for (const forbiddenChar of MultipleFilesUploadComponent.FORBIDDEN_CHARACTERS) {
      if (file.name.includes(forbiddenChar)) {
        this.onError.emit("Impossible d'ajouter le fichier \"" +
            file.name +
            '", il contient un des caractères non autorisés : ' +
            MultipleFilesUploadComponent.FORBIDDEN_CHARACTERS.join(" "));
        return false;
      }
    }
    if (this.files.length >= MultipleFilesUploadComponent.NB_MAX_FILE) {
        this.onError.emit("Impossible d'ajouter le fichier \"" +
            file.name +
            '", le nombre maximum de 10 fichiers ne peut être est dépassé.');
        return false;
    }
    if (!this.allowedExtensions.includes(UtilsService.getFileExtension(file.name).toLowerCase())) {
        this.onError.emit("Impossible d'ajouter le fichier \"" +
            file.name +
            '", les types de fichiers autorisés sont : ' + this.allowedExtensions.join(", "));
        return false;
    }
    return true;
  }

}
