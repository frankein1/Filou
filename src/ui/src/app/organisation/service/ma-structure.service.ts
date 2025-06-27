// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({
    providedIn: 'root'
})
export class MaStructureService {
    private structureData = new BehaviorSubject<any>(null);
    currentData = this.structureData.asObservable();

    sendData(data: any) {
        this.structureData.next(data);
    }
}
