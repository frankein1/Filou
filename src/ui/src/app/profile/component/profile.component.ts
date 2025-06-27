// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, OnInit } from '@angular/core';
import { Router } from "@angular/router";
import { ProfileService } from '../service/profile.service';
import { ProfileData } from '../dto/profile.interface';

@Component({
    selector: 'app-profile',
    templateUrl: './profile.component.html',
    styleUrl: './profile.component.scss'
})

export class ProfileComponent implements OnInit{

    profileData: ProfileData;
    
    constructor(private router: Router,
         private profileService: ProfileService) {
    }

    ngOnInit() {
        this.initInfosUser();
    }

    initInfosUser() {
        this.profileService.profileData$.subscribe({
            next: (profileData) => this.profileData = profileData
        });
        this.profileService.loadProfileData();
    }
}
