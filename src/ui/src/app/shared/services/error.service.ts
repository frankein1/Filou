// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { EnvService } from "./env.service";
import { NavigationError } from "../models/navigation-error-dto";

@Injectable({
  providedIn: "root",
})
export class ErrorService {

  private readonly URI;
  private lastRequestTimeKey = 'lastErrorRequestTime'; 

  constructor(
    private http: HttpClient,
    private env: EnvService
  ) {
    this.URI = `${this.env.apiUrl}/error`;
  }

  errorMessages: string[];
  errorCode: string;

  get errorMessage() {
    return this.errorMessages;
  }

  private isCanSendRequest(): boolean {
    const lastRequestTime = sessionStorage.getItem(this.lastRequestTimeKey);
    if (!lastRequestTime) {
      return true; 
    }
    const timeDiff = new Date().getTime() - new Date(lastRequestTime).getTime();
    return timeDiff >= 60000;
  }

  setError(code: string, er: string[]) {
    this.errorMessages = er;
    this.errorCode = code;
  }

  sendError() {
    if (this.isCanSendRequest) {
      const errorCode = this.errorCode || "UNKNOWN_ERROR";
      const error : NavigationError= {code : errorCode};
      this.http.post<NavigationError>(`${this.URI}`, error).subscribe();
    }
  }
}
