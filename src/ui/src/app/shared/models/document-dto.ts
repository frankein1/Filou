// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export class DocumentDto {
  is_directory: boolean;
  path: string;
  name: string;
  permissions: string[];
  documents: DocumentDto[];
  expected: boolean;
  contentType: string;
  folder: string;
  folderPath: string;
  displayAll = false;
  modificationDate: Date;
  nbDocuments: number;
  fileId : string;
  previewUrl : string;
  previewLoaded = false;
  firstSouvenir : DocumentDto;
  uploadDate : string;
  category : string;
  categoryCode : string;
  
  souvenirDate : string;
  souvenirDescription : string;
  souvenirPlace : string;
  souvenirName : string;
  souvenirAuthorFirstName : string;
  souvenirAuthorFamilyName : string
}

export  enum DocumentPermission {
  READ = "READ",
  WRITE = "WRITE",
  SHARE = "SHARE",
  DELETE = "DELETE"
}