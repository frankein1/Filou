// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, HostListener, OnInit } from '@angular/core';
import { User } from "../../../shared/models/user";
import { CaratereChildDto, CenterOfInterestDto, MycaratereDto } from "../../dto/identity.interface";
import { NgbModal } from "@ng-bootstrap/ng-bootstrap";
import { AuthentificationService } from "../../../shared";
import { ProfileService } from "../../service/profile.service";
import { ProfileData } from "../../dto/profile.interface";
import { EditCenterOfInterestModalComponent } from "./popup/edit-center-of-interest-modal/edit-center-of-interest-modal.component";
import { EditMyCaractereModalComponent } from "./popup/edit-my-caractere-modal/edit-my-caractere-modal.component";
import { Section } from '../../dto/section.interface';
import { ChildService } from 'src/app/child/service/child.service';
import {TagColor, TagSize} from "../../../shared/constants/tag.enum";

@Component({
  selector: 'app-personnalite',
  templateUrl: './personnalite.component.html',
  styleUrl: './personnalite.component.scss'
})
export class PersonnaliteComponent implements OnInit {
  user: User;
  profileData: ProfileData = null;
  myCaratere: MycaratereDto;
  caratereChild: CaratereChildDto;
  centerOfInterest: CenterOfInterestDto;
  selectedSection: string = 'myCaractereNavItem';
  childId: any;

  constructor(private profileService: ProfileService,
    private modalService: NgbModal,
    private authentificationService: AuthentificationService,
    private childService: ChildService
  ) {
  }

  ngOnInit(): void {

    //default anchor section
    !this.hasPermission('CHARACTER_VIEW') ? this.selectedSection = Section.CENTER_OF_INTEREST : this.selectedSection = Section.MY_CARACTERE;

    this.profileService.getProfile().subscribe((profileData: ProfileData) => {
      this.profileData = profileData;
      if (profileData && profileData.portrait) {
        this.caratereChild = profileData.portrait.caratereChild;
        this.centerOfInterest = profileData.portrait?.centerOfInterest;
        this.myCaratere = profileData.portrait.myCaratere;
      }
    });
    this.authentificationService.getCurrentUser().subscribe((user: User) => {
      this.user = user;
    });
  }

  hasPermission(permission: string): boolean {
    return this.authentificationService.userHasPermission(permission);
  }

  @HostListener('window:scroll', [])
  onScroll(): void {
    const btn = document.getElementById('backToTopBtn');
    btn.style.display = window.pageYOffset > 100 ? 'block' : 'none';
    const sections = [
      { id: Section.MY_CARACTERE, offsetTop: document.getElementById(Section.MY_CARACTERE)?.offsetTop || 0 },
      { id: Section.CENTER_OF_INTEREST, offsetTop: document.getElementById(Section.CENTER_OF_INTEREST)?.offsetTop || 0 }
    ];

    const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
    const maxScrollPosition = document.documentElement.scrollHeight - window.innerHeight;
    if (currentScrollPosition >= maxScrollPosition) {
      this.selectedSection = Section.CENTER_OF_INTEREST;
    } else {
      for (let i = sections.length - 1; i >= 0; i--) {
        if (currentScrollPosition >= sections[i].offsetTop - 500) {
          this.selectedSection = sections[i].id;
          break;
        }
      }
    }
  }

  isRoleChild(): boolean {
    return this.childService.isRoleChild(this.user);
  }

  scrollToTop() {
    this.profileService.scrollToTop();
  }

  scrollToSection(sectionId: string): void {
    this.profileService.scrollToSection(sectionId);
  }

  openEditCenterOfInterestModal() {
    const modalRef = this.modalService.open(EditCenterOfInterestModalComponent,
      { size: 'lg', centered: true, backdrop: 'static', backdropClass: 'customBackdrop' });
    modalRef.componentInstance.centerOfInterest =
      this.centerOfInterest && this.centerOfInterest != null && this.centerOfInterest != undefined
        ? this.centerOfInterest
        : null;
    modalRef.result.then(
      (updatedCenterOfInterest) => {
        if (updatedCenterOfInterest) {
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

  openEditMyCaractereModal() {
    const modalRef = this.modalService.open(EditMyCaractereModalComponent, { size: 'lg', centered: true, backdrop: 'static', backdropClass: 'customBackdrop' });
    modalRef.componentInstance.myCaratere = this.myCaratere && this.myCaratere != null && this.myCaratere != undefined
      ? this.myCaratere
      : null;
    modalRef.result.then(
      (updatedMyCaratere) => {
        if (updatedMyCaratere) {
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

  generateMessage(messageType: string) {
    const userType = this.childService.isRoleChild(this.user) ? 'young_labels' : 'other_labels';
    return `menuProfilEnfant.menu4.${userType}.${messageType}`;
  }

  isDataLoaded(): boolean {
    return (this.profileData !== null && this.profileData !== undefined);
  }


    protected readonly TagColor = TagColor;
  protected readonly TagSize = TagSize;
}
