// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

export class FileUploadDto {
  progress = 0;
  content: File;
  name: string;
  alreadyUploaded: boolean;
  success = false;
  error = false;

  //Extra data for souvenirs
  souvenirOriginalDate: Date;
  souvenirDescription: string;
  souvenirPlace: string;
  souvenirName : string;

  constructor(name: string, alreadyUploaded: boolean) {
    this.alreadyUploaded = alreadyUploaded;
    this.name = name;
  }
}
