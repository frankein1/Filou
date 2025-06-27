// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { DatePipe } from '@angular/common';
import { Component, HostListener, OnInit } from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { EditSleepModalComponent } from './popup/edit-sleep-modal/edit-sleep-modal.component';
import { TranslateService } from "@ngx-translate/core";
import { EditHygieneModalComponent } from './popup/edit-hygiene-modal/edit-hygiene-modal.component';
import { EditMealModalComponent } from './popup/edit-meal-modal/edit-meal-modal.component';
import { Subscription } from 'rxjs';
import { HabitsService } from '../../service/habits.service';
import { Habits } from '../../dto/habits.interface';
import { AuthentificationService } from 'src/app/shared';
import { User } from 'src/app/shared/models/user';
import { EditCaractereOfChildModalComponent } from '../personnalite/popup/edit-caractere-of-child-modal/edit-caractere-of-child-modal.component';
import { CaratereChildDto, CenterOfInterestDto, MycaratereDto } from '../../dto/identity.interface';
import { ProfileService } from '../../service/profile.service';
import { ProfileData } from '../../dto/profile.interface';
import { Section } from '../../dto/section.interface';

@Component({
  selector: 'app-habitudes',
  templateUrl: './habitudes.component.html',
  styleUrl: './habitudes.component.scss',
  providers: [DatePipe]
})
export class HabitudesComponent implements OnInit {

  profileData: ProfileData;
  selectedSection: string = Section.SLEEP;
  user: User;

  selectedDiet: string = 'Aucun';

  habits: Habits
  caratereChild: CaratereChildDto;
  centerOfInterest: CenterOfInterestDto;
  myCaratere: MycaratereDto;


  constructor(private modalService: NgbModal,
    private translate: TranslateService,
    private habitsService: HabitsService,
    private authentificationService: AuthentificationService,
    private profileService: ProfileService) {
  }

  ngOnInit() {
    this.selectedSection = Section.CARACTERE;
    this.loadHabits();
    this.loadPersonality();
    this.initInfosUser();
  }

  loadPersonality() {
    this.profileService.getProfile().subscribe((profileData: ProfileData) => {
      if (profileData) {
        this.profileData = profileData;
        if (profileData.portrait) {
          this.caratereChild = profileData.portrait.caratereChild;
          this.centerOfInterest = profileData.portrait.centerOfInterest;
          this.myCaratere = profileData.portrait.myCaratere;
        }
      }
    });
  }

  initInfosUser() {
    this.authentificationService.getCurrentUser().subscribe((user : User) => {
      this.user = user;
    });
  }

  loadHabits(): void {
    const childId = localStorage.getItem('childId');
    this.habitsService.getHabits(childId).subscribe(
      habits => {
        this.habits = habits
      });
  }

  hasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  openEditSleepModal() {
    const modalRef = this.modalService.open(EditSleepModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.sleep = this.habits?.sleep != null
      ? this.habits?.sleep
      : {};
    modalRef.result.then(
      (sleep) => {
        if (sleep) {
          this.loadHabits();
        }
      },
      (reason) => {
      }
    );
  }

  openEditHygieneModal() {
    const modalRef = this.modalService.open(EditHygieneModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.hygiene = this.habits?.hygiene != null
      ? this.habits?.hygiene
      : {};
    modalRef.result.then(
      (hygiene) => {
        if (hygiene) {
          this.loadHabits();
        }
      },
      (reason) => {
      }
    );
  }

  openEditMealModal() {
    const modalRef = this.modalService.open(EditMealModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.meal = this.habits?.meal != null
      ? this.habits?.meal
      : {};
    modalRef.result.then(
      (meal) => {
        if (meal) {
          this.loadHabits();
        }
      },
      (reason) => {
      }
    );
  }

  scrollToTop() {
    this.profileService.scrollToTop();
  }

  scrollToSection(sectionId: string): void {
    this.profileService.scrollToSection(sectionId);
  }

  openEditCaratereChildModal() {
    const modalRef = this.modalService.open(EditCaractereOfChildModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.caratereChild = this.caratereChild && this.caratereChild != null && this.caratereChild != undefined
      ? this.caratereChild
      : null;
    modalRef.result.then(
      (updatedcaratereChild) => {
        if (updatedcaratereChild) {
          this.profileService.getProfile().subscribe(response => {
            if (response.portrait) {
              this.caratereChild = response.portrait.caratereChild;
              this.centerOfInterest = response.portrait.centerOfInterest;
              this.myCaratere = response.portrait.myCaratere;
            }
          });
        }
      },
      (reason) => {
      }
    );
  }

  @HostListener('window:scroll', [])
  onScroll(): void {
    const btn = document.getElementById('backToTopBtn');
    btn.style.display = window.pageYOffset > 100 ? 'block' : 'none';
    const sections = [
      { id: Section.CARACTERE, offsetTop: document.getElementById(Section.CARACTERE)?.offsetTop || 0 },
      { id: Section.SLEEP, offsetTop: document.getElementById(Section.SLEEP)?.offsetTop || 0 },
      { id: Section.HYGIENE, offsetTop: document.getElementById(Section.HYGIENE)?.offsetTop || 0 },
      { id: Section.MEAL, offsetTop: document.getElementById(Section.MEAL)?.offsetTop || 0 },
    ];

    const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
    const maxScrollPosition = document.documentElement.scrollHeight - window.innerHeight;
    if (currentScrollPosition >= maxScrollPosition) {
      this.selectedSection = Section.MEAL;
    } else {
      for (let i = sections.length - 1; i >= 0; i--) {
        if (currentScrollPosition >= sections[i].offsetTop - 500) {
          this.selectedSection = sections[i].id;
          break;
        }
      }
    }
  }

}
