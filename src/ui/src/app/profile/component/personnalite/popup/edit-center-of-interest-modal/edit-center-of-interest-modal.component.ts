// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, ElementRef, Input, OnInit, ViewChild} from '@angular/core';
import {NgbActiveModal} from "@ng-bootstrap/ng-bootstrap";
import {FormArray, FormBuilder, FormGroup} from "@angular/forms";
import {ToastService} from "../../../../../shared/services/toast.service";
import {PortraitService} from "../../../../service/portrait.service";
import {DatePipe} from "@angular/common";
import {AuthentificationService} from "../../../../../shared";
import { ChildService } from 'src/app/child/service/child.service';
import { SecurityService } from 'src/security/service/oauth-security.service';
import {VerticalTab, VerticalTabElement} from "../../../../../shared/component/vertical-tab/vertical-tab-dto";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-edit-center-of-interest-modal',
  templateUrl: './edit-center-of-interest-modal.component.html',
  styleUrl: './edit-center-of-interest-modal.component.scss',
  providers: [DatePipe]

})
export class EditCenterOfInterestModalComponent implements OnInit, VerticalTab{
  @Input() centerOfInterest: any;
  centerOfInterestForm: FormGroup;
  @ViewChild('foodInput') foodInput: ElementRef;
  @ViewChild('dislikeFoodInput') dislikeFoodInput: ElementRef;
  @ViewChild('musicInput') musicInput: ElementRef;
  @ViewChild('serieInput') serieInput: ElementRef;
  @ViewChild('tempsInput') tempsInput: ElementRef;
  @ViewChild('livreInput') livreInput: ElementRef;

  constructor(public activeModal: NgbActiveModal,
              private fb: FormBuilder,
              private toastService: ToastService,
              private portraitService: PortraitService,
              private  datePipe : DatePipe,
              private  childService : ChildService,
              private  securityService : SecurityService,
              private translateService: TranslateService) {
    this.centerOfInterestForm = this.fb.group({
      animalPrefere: [''],
      couleurPreferee: [''],
      ceQuilAdoreManger: this.fb.array([]),
      ceQuilNaimePasManger: this.fb.array([]),
      livresOuBandesDessineesPreferes: this.fb.array([]),
      musiquesOuArtistesPreferes: this.fb.array([]),
      seriesOuFilmsPreferes: this.fb.array([]),
      passeTemps: this.fb.array([])
    });
  }

  ngOnInit(): void {
    if (this.centerOfInterest) {
      this.centerOfInterestForm.patchValue({
        animalPrefere: this.centerOfInterest.animalPrefere,
        couleurPreferee: this.centerOfInterest.couleurPreferee,
        ceQuilAdoreManger: this.centerOfInterest.ceQuilAdoreManger,
        ceQuilNaimePasManger: this.centerOfInterest.ceQuilNaimePasManger,
        livresOuBandesDessineesPreferes: this.centerOfInterest.livresOuBandesDessineesPreferes,
        musiquesOuArtistesPreferes: this.centerOfInterest.musiquesOuArtistesPreferes,
        seriesOuFilmsPreferes: this.centerOfInterest.seriesOuFilmsPreferes,
        passeTemps: this.centerOfInterest.passeTemps,
      });
    }
    this.updateFormArray('ceQuilAdoreManger', this.centerOfInterest?.ceQuilAdoreManger || []);
    this.updateFormArray('ceQuilNaimePasManger', this.centerOfInterest?.ceQuilNaimePasManger || []);
    this.updateFormArray('musiquesOuArtistesPreferes', this.centerOfInterest?.musiquesOuArtistesPreferes || []);
    this.updateFormArray('seriesOuFilmsPreferes', this.centerOfInterest?.seriesOuFilmsPreferes || []);
    this.updateFormArray('livresOuBandesDessineesPreferes', this.centerOfInterest?.livresOuBandesDessineesPreferes || []);
    this.updateFormArray('passeTemps', this.centerOfInterest?.passeTemps || []);

    //Init tab
    this.tabs = this.genTabsVerticalTabs;
    this.activeTab = this.tabs.length > 0 ? this.tabs[0] : null;
  }

  //Tab manager
  tabs: VerticalTabElement[];
  activeTab: VerticalTabElement;

  onTabChange(newTab: VerticalTabElement): void {
    this.activeTab = newTab;
  }

  get genTabsVerticalTabs(): VerticalTabElement[]{
    return [{ label: this.translateService.instant(this.getGenericMessage("couleurEtAnimal")), value: 'couleurEtAnimal' },
      { label: this.translateService.instant(this.getGenericMessage("alimentation")), value: 'alimentation' },
      { label: this.translateService.instant(this.getGenericMessage("divertissement")), value: 'divertissement' }]
  }

  updateFormArray(arrayName: string, values: string[]) {
    const formArray = this.centerOfInterestForm.get(arrayName) as FormArray;
    if (!formArray) {
      console.error(`FormArray ${arrayName} does not exist.`);
      return;
    }
    formArray.clear();
    values.forEach(value => formArray.push(this.fb.control(value)));
  }

  get favoriteFoodsArray (): FormArray {
    return this.centerOfInterestForm.get('ceQuilAdoreManger') as FormArray;
  }
  get dislikedFoodsArray(): FormArray {
    return this.centerOfInterestForm.get('ceQuilNaimePasManger') as FormArray;
  }
  removeFood(index: number) {
    this.favoriteFoodsArray.removeAt(index);
    this.centerOfInterestForm.markAsDirty();
    this.centerOfInterestForm.markAsDirty();
  }
  removeDislikedFood(index: number) {
    this.dislikedFoodsArray.removeAt(index);
    this.centerOfInterestForm.markAsDirty();
  }
  addFood(event: KeyboardEvent) {
    event.preventDefault();
    const input = this.foodInput.nativeElement.value.trim();
    if (input && input.length <= 20 && this.favoriteFoodsArray.length < 10) {
      this.favoriteFoodsArray.push(this.fb.control(input));
      this.centerOfInterestForm.markAsDirty();
      this.foodInput.nativeElement.value = '';
    } else if (input.length > 20) {
      this.toastService.show(`Le nom du repas est trop long, maximum : 20 caractères.`, { classname: 'bg-danger text-white', delay: 3000 });
    } else if (this.favoriteFoodsArray.length >= 10) {
      this.toastService.show(`Vous avez atteint la limite de 10 options de repas.`, { classname: 'bg-danger text-white', delay: 3000 });
    }
  }

  handleBackspace(event: KeyboardEvent) {
    const inputElement = this.foodInput.nativeElement;
    if (!inputElement.value && this.favoriteFoodsArray.length > 0) {
      event.preventDefault();
      this.favoriteFoodsArray.removeAt(this.favoriteFoodsArray.length - 1);
      this.centerOfInterestForm.markAsDirty();
    }
  }

  virguleKeydown(event: KeyboardEvent) {
    const inputElement = this.foodInput.nativeElement;
    const inputValue = inputElement.value.trim();
    if (event.key === ',') {
      event.preventDefault();
      if (inputValue) {
        if (inputValue && !this.favoriteFoodsArray.controls.some(option => option.value === inputValue)) {
          this.favoriteFoodsArray.push(this.fb.control(inputValue));
          this.centerOfInterestForm.markAsDirty();
        }
        inputElement.value = '';
      }
    }
  }
  addDislikedFood(event: KeyboardEvent) {
    event.preventDefault();
    const input = this.dislikeFoodInput.nativeElement.value.trim();
    if (input && input.length <= 20 && this.dislikedFoodsArray.length < 10) {
      this.dislikedFoodsArray.push(this.fb.control(input));
      this.centerOfInterestForm.markAsDirty();
      this.dislikeFoodInput.nativeElement.value = '';
    } else if (input.length > 20) {
      this.toastService.show(`Le nom du repas est trop long, maximum : 20 caractères.`, { classname: 'bg-danger text-white', delay: 3000 });
    } else if (this.dislikedFoodsArray.length >= 10) {
      this.toastService.show(`Vous avez atteint la limite de 10 options de repas.`, { classname: 'bg-danger text-white', delay: 3000 });
    }
  }

  handleDislikeBackspace(event: KeyboardEvent) {
    const inputElement = this.dislikeFoodInput.nativeElement;
    if (!inputElement.value && this.dislikedFoodsArray.length > 0) {
      event.preventDefault();
      this.dislikedFoodsArray.removeAt(this.dislikedFoodsArray.length - 1);
      this.centerOfInterestForm.markAsDirty();
    }
  }

  virguleDislikeKeydown(event: KeyboardEvent) {
    const inputElement = this.dislikeFoodInput.nativeElement;
    const inputValue = inputElement.value.trim();
    if (event.key === ',') {
      event.preventDefault();
      if (inputValue) {
        if (!this.dislikedFoodsArray.controls.some(option => option.value === inputValue)) {
          this.dislikedFoodsArray.push(this.fb.control(inputValue));
          this.centerOfInterestForm.markAsDirty();
        }
        inputElement.value = '';
      }
    }
  }
  addFavoriteMusic(event: KeyboardEvent) {
    event.preventDefault();
    const input = this.musicInput.nativeElement.value.trim();
    if (input && input.length <= 30 && this.favoriteMusicArray.length < 10) {
      this.favoriteMusicArray.push(this.fb.control(input));
      this.centerOfInterestForm.markAsDirty();
      this.musicInput.nativeElement.value = '';
    } else if (input.length > 30) {
      this.toastService.show(`Le nom de la musique ou de l'artiste est trop long, maximum : 30 caractères.`, { classname: 'bg-danger text-white', delay: 3000 });
    } else if (this.favoriteMusicArray.length >= 10) {
      this.toastService.show(`Vous avez atteint la limite de 10 options.`, { classname: 'bg-danger text-white', delay: 3000 });
    }
  }

  handleMusicBackspace(event: KeyboardEvent) {
    const inputElement = this.musicInput.nativeElement;
    if (!inputElement.value && this.favoriteMusicArray.length > 0) {
      event.preventDefault();
      this.favoriteMusicArray.removeAt(this.favoriteMusicArray.length - 1);
      this.centerOfInterestForm.markAsDirty();
    }
  }

  virguleMusicKeydown(event: KeyboardEvent) {
    const inputElement = this.musicInput.nativeElement;
    const inputValue = inputElement.value.trim();
    if (event.key === ',') {
      event.preventDefault();
      if (inputValue) {
        if (!this.favoriteMusicArray.controls.some(option => option.value === inputValue)) {
          this.favoriteMusicArray.push(this.fb.control(inputValue));
          this.centerOfInterestForm.markAsDirty();
        }
        inputElement.value = '';
      }
    }
  }
  removeFavoriteMusic(index: number) {
    this.favoriteMusicArray.removeAt(index);
    this.centerOfInterestForm.markAsDirty();
  }
  get favoriteMusicArray(): FormArray {
    return this.centerOfInterestForm.get('musiquesOuArtistesPreferes') as FormArray;
  }
  addFavoriteSerie(event: KeyboardEvent) {
    event.preventDefault();
    const input = this.serieInput.nativeElement.value.trim();
    if (input && input.length <= 30 && this.favoriteSeriesArray.length < 10) {
      this.favoriteSeriesArray.push(this.fb.control(input));
      this.centerOfInterestForm.markAsDirty();
      this.serieInput.nativeElement.value = '';
    } else if (input.length > 30) {
      this.toastService.show(`Le nom de la série ou du film est trop long, maximum : 30 caractères.`, { classname: 'bg-danger text-white', delay: 3000 });
    } else if (this.favoriteSeriesArray.length >= 10) {
      this.toastService.show(`Vous avez atteint la limite de 10 options.`, { classname: 'bg-danger text-white', delay: 3000 });
    }
  }

  handleSerieBackspace(event: KeyboardEvent) {
    const inputElement = this.serieInput.nativeElement;
    if (!inputElement.value && this.favoriteSeriesArray.length > 0) {
      event.preventDefault();
      this.favoriteSeriesArray.removeAt(this.favoriteSeriesArray.length - 1);
      this.centerOfInterestForm.markAsDirty();
    }
  }

  virguleSerieKeydown(event: KeyboardEvent) {
    const inputElement = this.serieInput.nativeElement;
    const inputValue = inputElement.value.trim();
    if (event.key === ',') {
      event.preventDefault();
      if (inputValue) {
        if (!this.favoriteSeriesArray.controls.some(option => option.value === inputValue)) {
          this.favoriteSeriesArray.push(this.fb.control(inputValue));
          this.centerOfInterestForm.markAsDirty();
        }
        inputElement.value = '';
      }
    }
  }

  removeFavoriteSerie(index: number) {
    this.favoriteSeriesArray.removeAt(index);
    this.centerOfInterestForm.markAsDirty();
  }

  get favoriteSeriesArray(): FormArray {
    return this.centerOfInterestForm.get('seriesOuFilmsPreferes') as FormArray;
  }
  addFavoriteBook(event: KeyboardEvent) {
    event.preventDefault();
    const input = this.livreInput.nativeElement.value.trim();
    if (input && input.length <= 30 && this.favoriteBooksArray.length < 10) {
      this.favoriteBooksArray.push(this.fb.control(input));
      this.centerOfInterestForm.markAsDirty();
      this.livreInput.nativeElement.value = '';
    } else if (input.length > 30) {
      this.toastService.show(`Le nom du livre ou de la bande dessinée est trop long, maximum : 30 caractères.`, { classname: 'bg-danger text-white', delay: 3000 });
    } else if (this.favoriteBooksArray.length >= 10) {
      this.toastService.show(`Vous avez atteint la limite de 10 options.`, { classname: 'bg-danger text-white', delay: 3000 });
    }
  }

  handleBookBackspace(event: KeyboardEvent) {
    const inputElement = this.livreInput.nativeElement;
    if (!inputElement.value && this.favoriteBooksArray.length > 0) {
      event.preventDefault();
      this.favoriteBooksArray.removeAt(this.favoriteBooksArray.length - 1);
      this.centerOfInterestForm.markAsDirty();
    }
  }

  virguleBookKeydown(event: KeyboardEvent) {
    const inputElement = this.livreInput.nativeElement;
    const inputValue = inputElement.value.trim();
    if (event.key === ',') {
      event.preventDefault();
      if (inputValue) {
        if (!this.favoriteBooksArray.controls.some(option => option.value === inputValue)) {
          this.favoriteBooksArray.push(this.fb.control(inputValue));
          this.centerOfInterestForm.markAsDirty();
        }
        inputElement.value = '';
      }
    }
  }

  removeFavoriteBook(index: number) {
    this.favoriteBooksArray.removeAt(index);
    this.centerOfInterestForm.markAsDirty();
  }

  get favoriteBooksArray(): FormArray {
    return this.centerOfInterestForm.get('livresOuBandesDessineesPreferes') as FormArray;
  }
  addFavoriteHobby(event: KeyboardEvent) {
    event.preventDefault();
    const input = this.tempsInput.nativeElement.value.trim();
    if (input && input.length <= 30 && this.favoriteHobbiesArray.length < 10) {
      this.favoriteHobbiesArray.push(this.fb.control(input));
      this.centerOfInterestForm.markAsDirty();
      this.tempsInput.nativeElement.value = '';
    } else if (input.length > 30) {
      this.toastService.show(`Le nom du passe-temps est trop long, maximum : 30 caractères.`, { classname: 'bg-danger text-white', delay: 3000 });
    } else if (this.favoriteHobbiesArray.length >= 10) {
      this.toastService.show(`Vous avez atteint la limite de 10 options.`, { classname: 'bg-danger text-white', delay: 3000 });
    }
  }

  handleHobbyBackspace(event: KeyboardEvent) {
    const inputElement = this.tempsInput.nativeElement;
    if (!inputElement.value && this.favoriteHobbiesArray.length > 0) {
      event.preventDefault();
      this.favoriteHobbiesArray.removeAt(this.favoriteHobbiesArray.length - 1);
      this.centerOfInterestForm.markAsDirty();
    }
  }

  virguleHobbyKeydown(event: KeyboardEvent) {
    const inputElement = this.tempsInput.nativeElement;
    const inputValue = inputElement.value.trim();
    if (event.key === ',') {
      event.preventDefault();
      if (inputValue) {
        if (!this.favoriteHobbiesArray.controls.some(option => option.value === inputValue)) {
          this.favoriteHobbiesArray.push(this.fb.control(inputValue));
          this.centerOfInterestForm.markAsDirty();
        }
        inputElement.value = '';
      }
    }
  }

  removeFavoriteHobby(index: number) {
    this.favoriteHobbiesArray.removeAt(index);
  }

  get favoriteHobbiesArray(): FormArray {
    return this.centerOfInterestForm.get('passeTemps') as FormArray;
  }

  saveChanges() {
    this.centerOfInterestForm.markAllAsTouched();
    if (!this.centerOfInterestForm.valid ){
      this.toastService.show('Veuillez corriger les erreurs dans le formulaire avant de continuer.', { classname: 'bg-danger text-light', delay: 5000 });
      return;
    }
    const currentDate = this.datePipe.transform(new Date(), 'dd/MM/yyyy');
    const payload = {
      ...this.centerOfInterestForm.value,
      lastEdit: currentDate
    };
    this.portraitService.putCenterOfInterest(payload).subscribe({
      next: response => {
        this.activeModal.close(this.centerOfInterestForm.value);
        this.onUpdateSuccess()
      },
      error: error => {
        console.error('Erreur lors de la sauvegarde des données :', error);
        this.activeModal.dismiss(error);
        this.onUpdateError()
      }
    });
  }
  cancel() {
    if(this.centerOfInterest){
      this.centerOfInterestForm.reset(this.centerOfInterest);
    }
    this.activeModal.dismiss('cancel');
  }
  onUpdateSuccess() {
    this.toastService.show(`Données modifiées avec succès`, { classname: 'bg-success text-white', delay: 3000 });
  }
  onUpdateError() {
    this.toastService.show(`Erreur lors de la mise à jour des données.`, { classname: 'bg-danger text-white', delay: 3000 });
  }

  generateMessage(messageType: string){
    const user = this.securityService.getConnectedUser();
    const userType = this.childService.isRoleChild(user) ? 'young_labels' : 'other_labels';
    return `menuProfilEnfant.menu4.${userType}.popupEditCenterOfInterest.${messageType}`;
  }

  getGenericMessage(messageType: string){
    return `menuProfilEnfant.menu4.popupEditCenterOfInterest.${messageType}`;
  }

}
