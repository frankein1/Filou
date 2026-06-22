// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, HostListener, OnInit } from '@angular/core';
import { DatePipe } from "@angular/common";
import { User } from "../../../shared/models/user";
import { ProfileData } from "../../dto/profile.interface";
import { ProfileService } from "../../service/profile.service";
import { AuthentificationService } from "../../../shared";
import { NgbModal } from "@ng-bootstrap/ng-bootstrap";
import { EditEducationModalComponent } from "./popup/edit-education-modal/edit-education-modal.component";
import { EditHealthyModalComponent } from "./popup/edit-healthy-modal/edit-healthy-modal.component";
import { EditHobbiesModalComponent } from "./popup/edit-hobbies-modal/edit-hobbies-modal.component";
import { cloneDeep } from 'lodash';
import { th } from 'date-fns/locale';
import { Family } from '../../dto/identity.interface';
import { Section } from '../../dto/section.interface';

@Component({
  selector: 'app-fiche-identite',
  templateUrl: './fiche-identite.component.html',
  styleUrl: './fiche-identite.component.scss',
  providers: [DatePipe]
})
export class FicheIdentiteComponent implements OnInit {
  user: User;
  profileData: ProfileData;
  selectedSection: string = Section.IDENTITY;
  latestEducation: any;

  constructor(private profileService: ProfileService,
    private modalService: NgbModal,
    private authentificationService: AuthentificationService) {
  }

  ngOnInit() {
    this.profileService.getProfile().subscribe((profileData: ProfileData) => {
      if (profileData) {
        this.profileData = profileData;
        this.setLatestEducation();
      }
    });
    this.initInfosUser();
  }

  setLatestEducation() {
    if (this.profileData?.educations && this.profileData.educations.length > 0) {
      this.latestEducation = this.profileData.educations
        .sort((a, b) => b.anneeScolaire.localeCompare(a.anneeScolaire))[0];
    } else {
      this.latestEducation = [{}]
    }
  }

  initInfosUser() {
    this.authentificationService.getCurrentUser().subscribe((user : User) => {
      this.user = user;
    });
  }

  @HostListener('window:scroll', [])
  onScroll(): void {
    const btn = document.getElementById('backToTopBtn');
    btn.style.display = window.pageYOffset > 100 ? 'block' : 'none';
    const sections = [
      { id: Section.IDENTITY, offsetTop: document.getElementById(Section.IDENTITY)?.offsetTop || 0 },
      { id: Section.HEALTH, offsetTop: document.getElementById(Section.HEALTH)?.offsetTop || 0 },
      { id: Section.EDUCATION, offsetTop: document.getElementById(Section.EDUCATION)?.offsetTop || 0 },
      { id: Section.HOBBIES, offsetTop: document.getElementById(Section.HOBBIES)?.offsetTop || 0 }
    ];
    const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
    const maxScrollPosition = document.documentElement.scrollHeight - window.innerHeight;
    if (currentScrollPosition >= maxScrollPosition) {
      this.selectedSection = Section.HOBBIES;
    } else {
      for (let i = sections.length - 1; i >= 0; i--) {
        if (currentScrollPosition >= sections[i].offsetTop - 500) {
          this.selectedSection = sections[i].id;
          break;
        }
      }
    }
  }

  scrollToTop() {
    this.profileService.scrollToTop();
  }

  scrollToSection(sectionId: string): void {
    this.profileService.scrollToSection(sectionId);
  }

  hasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  cleanAddress(address: string): string {
    if (!address) return '';
    return address.replace(/\n+/g, '\n').trim();
  }

  checkIfEmpty(family: Family): boolean {
    const person = family.person;
    return person.address == null && person.additionalRecipientDetails == null 
    && person.addressAdditionalDetails == null 
    && person.addressAdditionalDetails2 == null 
    && person.city == null && person.postalCode == null
  }

  getDynamicSchoolYear(): string {
    const currentDate = new Date();
    const currentYear = currentDate.getFullYear();
    const currentMonth = currentDate.getMonth();
  
    if (currentMonth >= 8) {
      return `${currentYear}-${currentYear + 1}`;
    } else {
      return `${currentYear - 1}-${currentYear}`;
    }
  }

  openEditEducationModal() {
    const currentSchoolYear = this.getDynamicSchoolYear();
    var educations = this.profileData.educations;
    if (!educations) {
      return;
    }
    const currentYearExists = educations.some(e => e.anneeScolaire === currentSchoolYear);
    if (!currentYearExists) {
      educations = [...educations, { "anneeScolaire": currentSchoolYear }];
    }
    const modalRef = this.modalService.open(EditEducationModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.educations = educations;
    modalRef.componentInstance.classes = this.profileData.schoolClasses.classes;
    modalRef.componentInstance.professions = this.profileData.schoolProfessions.professions;
    modalRef.result.then(
      (updatedEducations) => {
        if (updatedEducations) {
          this.profileService.getProfile().subscribe(response => {
            this.profileData = response;
            this.setLatestEducation();
          });
        }
      },
      (reason) => {
      }
    );
  }
  openEditSanteModal() {
    const modalRef = this.modalService.open(EditHealthyModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.healthyData = this.profileData?.health != null
      ? this.profileData.health
      : [];
    modalRef.result.then(
      (updatedHealths) => {
        if (updatedHealths) {
          this.profileService.getProfile().subscribe(response => {
            this.profileData = response;
          });
        }
      },
      (reason) => {
      }
    );
  }

  get age() {
    if (this.profileData?.identity?.dateOfBirthFormatted && this.profileData?.identity?.age) {
      return this.profileData.identity.dateOfBirthFormatted + " (" + this.profileData.identity.age + ")";
    }
    return "-";
  }

  openEditLoisirsModal() {
    const modalRef = this.modalService.open(EditHobbiesModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.hobbies = this.profileData?.hobbies && this.profileData.hobbies.length > 0
      ? cloneDeep(this.profileData.hobbies)
      : [{}];
    modalRef.result.then(
      (updatedHobbies) => {
        if (updatedHobbies) {
          this.profileService.getProfile().subscribe(response => {
            this.profileData = response;
          });
        }
      },
      () => {}
    );
  }
}
