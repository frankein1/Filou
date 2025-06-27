// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import { ProfileData } from '../profile/dto/profile.interface';
import { Router } from '@angular/router';
import { ProfileService } from '../profile/service/profile.service';

@Component({
  selector: 'app-contacts',
  templateUrl: './contacts.component.html',
  styleUrl: './contacts.component.scss'
})
export class ContactsComponent {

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
