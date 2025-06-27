// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Injectable } from '@angular/core';
import {BehaviorSubject, Subject} from 'rxjs';
import {NavigationEnd, Router} from "@angular/router";

@Injectable({
    providedIn: 'root'
})
export class RefreshService {
    private refreshTrigger = new Subject<void>();
    refresh$ = this.refreshTrigger.asObservable();


    private currentUrl = new BehaviorSubject<string>('');

    triggerRefresh() {
        this.refreshTrigger.next();
    }

    constructor(private router: Router) {
        this.router.events.subscribe(event => {
            if (event instanceof NavigationEnd) {
                this.currentUrl.next(event.urlAfterRedirects);
            }
        });
    }

    getCurrentUrl() {
        return this.currentUrl.asObservable();
    }
}
