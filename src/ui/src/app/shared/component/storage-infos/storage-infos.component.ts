// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges} from '@angular/core';
import {DocumentService} from "../../services/document.service";
import {QuotaDto} from "../../models/quotaDto";
import {NgClass, NgIf} from "@angular/common";

@Component({
  selector: 'app-storage-infos',
  standalone: true,
  imports: [
    NgIf,
    NgClass
  ],
  templateUrl: './storage-infos.component.html',
  styleUrl: './storage-infos.component.scss'
})
export class StorageInfosComponent implements OnInit {

  storageInfos: QuotaDto = null;
  @Output() loaded = new EventEmitter<unknown>();

  constructor(
      private documentService: DocumentService
  ) {  }

  ngOnInit(): void {
    //get storage infos
    this.documentService.getStorageInfos().subscribe({
      next: data => {
        this.storageInfos = data;
        this.loaded.emit();
      }
        , error: err => {
            console.error('Error fetching storage infos:', err);
            this.loaded.emit();
        }
    });
  }

  get progress() {
    return this.storageInfos ? (this.storageInfos.quota_used / this.storageInfos.quota_limit) * 100 : null;
  }

  scaleSize(size: number): string {
    if (size < 1024) {
      return size + ' MB';
    } else if (size < 1024 * 1024) {
      return (size / 1024).toFixed(2) + ' GB';
    } else if (size < 1024 * 1024 * 1024) {
        return (size / (1024 * 1024 * 1024)).toFixed(2) + ' TB';
    }
  }

  refreshStorageInfos() {
    this.storageInfos = null;
    //get storage infos
    this.documentService.getStorageInfos().subscribe({
      next: data => {
        this.storageInfos = data;
      }
      , error: err => {
        console.error('Error fetching storage infos:', err);
      }
    });
  }
}
