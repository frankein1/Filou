// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input } from "@angular/core";
import { UtilsService } from "src/app/shared";
import { User } from "src/app/shared/models/user";
import { DocumentDto } from "src/app/shared/models/document-dto";
import { ChildService } from "src/app/child/service/child.service";
import { Router } from "@angular/router";
import { DocumentService } from "src/app/shared/services/document.service";
import * as fileSaver from "file-saver";
import { ToastService } from "src/app/shared/services/toast.service";
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";

@Component({
  selector: "app-home-documents",
  templateUrl: "./home-documents.component.html",
  styleUrl: "./home-documents.component.scss",
})
export class HomeDocumentsComponent {

  documents: DocumentDto[];
  error: boolean = false;
  noRightMessage: string = '';

  @Input() user: User;

  constructor(
    private utilsService: UtilsService,
    private documentService: DocumentService,
    private router: Router,
    private toastService: ToastService,
    private navigationService: NavigationService
  ) {}

  ngOnInit() {
    this.getLastDocuments();
    this.buildMessage();
  }

  getLastDocuments() {
    this.utilsService.showSpinner();
    this.documentService.getLastDocuments().subscribe({
      next: (documents) => {
        this.documents = documents;
        this.error = false;
        this.utilsService.hideSpinner();
      },
      error: (e) => {
        console.error(e);
        this.error = true;
        this.utilsService.hideSpinner();
      },
    });
  }

  getIcon(documentName: string): string {
    return documentName.includes(".pdf") ? "assets/images/home/pdfIcon.svg" : "assets/images/home/fileIcon.svg";
  }

  showAllDocuments() {
    this.navigationService.relativeNavigateTo(NavigationEnum.DOCUMENT);
  }

  downloadDocument(document: DocumentDto) {
      this.documentService.downloadBig(document.path)
      this.toastService.show(`Le téléchargement du document "${document.name}" va commencer.`, {
        classname: 'bg-success text-white',
        delay: 5000});
  }

  buildMessage(){
    const codes = ['YOUNG', 'YOUNG_ADULT'];
    this.noRightMessage = codes.some(code => this.user.profile.code.includes(code)) ?
      "Pour accéder à cette partie, contacte ton référent" :
      "Pour accéder à cette partie, contactez le référent de l'enfant";
  }

  hasDocumentsRight(){
    return this.user.permissionsGroups.includes("DOCUMENT");
  }
}
