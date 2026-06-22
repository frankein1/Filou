// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, HostListener, OnInit } from '@angular/core';
import { User } from "../../../shared/models/user";
import { NgbModal } from "@ng-bootstrap/ng-bootstrap";
import {AuthentificationService, UtilsService} from "../../../shared";
import { FamilyService } from "../../service/family.service";
import { Family } from "../../dto/identity.interface";
import { TranslateService } from "@ngx-translate/core";
import { EditFamilleModalComponent } from "./popup/edit-famille-modal/edit-famille-modal.component";
import { ProfileData } from '../../dto/profile.interface';
import { ProfileService } from '../../service/profile.service';
import { RelationShip } from '../../dto/relationShip.interface';
import { Section } from '../../dto/section.interface';

@Component({
  selector: 'app-famille',
  templateUrl: './famille.component.html',
  styleUrl: './famille.component.scss'
})
export class FamilleComponent implements OnInit {
  mostRecentDate: string | null = null;
  profileData: ProfileData;
  user: User;
  fratices: Family[];
  othersMembers: Family[];
  selectedSection: string = Section.FAMILY;

  constructor(
    private familyService: FamilyService,
    private modalService: NgbModal,
    private translateService: TranslateService,
    private profileService: ProfileService,
    private authentificationService: AuthentificationService) {
  }

  ngOnInit(): void {
    this.profileService.getProfile().subscribe((profileData: ProfileData) => {
      this.profileData = profileData;
    });
    this.initInfosUser();
    this.familyService.getFamilyBychildId().subscribe(families => {
      this.fratices = families.filter(member => member.relationShip === RelationShip.SISTER || member.relationShip === RelationShip.BROTHER);
      this.othersMembers = families.filter(member => ![RelationShip.SISTER.toString(), RelationShip.BROTHER.toString()].includes(member.relationShip));
      this.mostRecentDate = this.findMostRecentMember(this.othersMembers);
    });

  }
  findMostRecentMember(othersMembers: Family[]): string | null {
    if (!othersMembers || othersMembers.length === 0) {
      return null;
    }

    return othersMembers
      .filter(member => member.lastEditDate)
      .map(member => {
        const [day, month, year] = member.lastEditDate.split('/');
        return { member, date: new Date(+year, +month - 1, +day) };
      })
      .sort((a, b) => b.date.getTime() - a.date.getTime())[0]?.member.lastEditDate || null;
  }

  initInfosUser() {
    this.authentificationService.getCurrentUser().subscribe((user: User) => {
      this.user = user;
    });
  }

  hasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }
  getRelationLabel(relationShip: string): string {
    const translationKey = `menuProfilEnfant.menu3.relation.${relationShip.toLowerCase()}`;
    return this.translateService.instant(translationKey);
  }
  getRelationIcon(relationShip: string): string {
    switch (relationShip.toLowerCase()) {
      case RelationShip.SISTER.toLowerCase():
        return 'assets/images/famille/iconeSoeur.svg';
      case RelationShip.BROTHER.toLowerCase():
        return 'assets/images/famille/iconeFrere.svg';
    }
  }
  cleanAddress(address: string): string {
    if (!address) return '';
    return address.replace(/\n+/g, '\n').trim();
  }

  checkIfEmptyAdress(family: Family): boolean {
    const person = family.person;
    if(!person) return true;
    return UtilsService.isEmptyString(person.address) && UtilsService.isEmptyString(person.additionalRecipientDetails)
    && UtilsService.isEmptyString(person.addressAdditionalDetails)
    && UtilsService.isEmptyString(person.addressAdditionalDetails2)
    && UtilsService.isEmptyString(person.city)
  }

  @HostListener('window:scroll', [])
  onScroll(): void {
    const btn = document.getElementById('backToTopBtn');
    btn.style.display = window.pageYOffset > 100 ? 'block' : 'none';
    const sections = [
      { id: Section.FAMILY, offsetTop: document.getElementById(Section.FAMILY)?.offsetTop || 0 },
      { id: Section.FRACTICE, offsetTop: document.getElementById(Section.FRACTICE)?.offsetTop || 0 },
      { id: Section.OTHER, offsetTop: document.getElementById(Section.OTHER)?.offsetTop || 0 }
    ];

    const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
    const maxScrollPosition = document.documentElement.scrollHeight - window.innerHeight;
    if (currentScrollPosition >= maxScrollPosition) {
      this.selectedSection = Section.OTHER;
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

  openEditFamilleModal() {
    const modalRef = this.modalService.open(EditFamilleModalComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.componentInstance.othersMembers = this.othersMembers && this.othersMembers.length > 0
      ? this.othersMembers.filter(member => !member.sourceDepartment)
      : [];
    modalRef.result.then(
      (updatedFamilles) => {
        if (updatedFamilles) {
          this.familyService.getFamilyBychildId().subscribe(response => {
            this.fratices = response.filter(member => member.relationShip === RelationShip.SISTER || member.relationShip === RelationShip.BROTHER);
            this.othersMembers = response.filter(member => ![RelationShip.SISTER.toString(), RelationShip.BROTHER.toString()].includes(member.relationShip));
            this.mostRecentDate = this.findMostRecentMember(this.othersMembers);
          });
        }
      },
      () => {}
    );
  }

}
