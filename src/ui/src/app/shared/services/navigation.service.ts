// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Injectable} from "@angular/core";
import {NavigationEnum} from "../constants/navigation.enum";
import {ActivatedRoute, Params, Router} from "@angular/router";
import { User } from "../models/user";

@Injectable({
    providedIn: 'root',
})
export class NavigationService {
   

    constructor(private router: Router, private route: ActivatedRoute) {}

    relativeNavigateTo(path: NavigationEnum, params: Params = {}): Promise<boolean> {
        return this.router.navigate([path], {queryParams: params});
    }

    absoluteNavigateTo(path: NavigationEnum): Promise<boolean> {
        return this.router.navigateByUrl(path);
    }

    routeContains(part: NavigationEnum) {
        return this.router.url.includes(part);
    }

    getQueryParams(key: string): any {
        return this.route.snapshot.queryParams[key];
    }

    getCurrentUrl(): string{
        return this.router.url;
    }
}