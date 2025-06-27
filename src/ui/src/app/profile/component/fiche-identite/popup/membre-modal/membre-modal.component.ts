// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, EventEmitter, Input, OnChanges, Output, SimpleChanges} from "@angular/core";
import {FormBuilder, FormGroup, Validators} from "@angular/forms";
import {TranslateService} from "@ngx-translate/core";

@Component({
  selector: 'app-membre-modal',
  templateUrl: './membre-modal.component.html',
  styleUrls: ['./membre-modal.component.scss']
})
export class MembreModalComponent implements OnChanges {
  @Input() membre: any;
  @Output() memberRemoved = new EventEmitter<number>();
  @Output() memberUpdated = new EventEmitter<any>();
  fonctionKeys: string[] = [];
  @Input() schoolProf: String[] = []

  memberForm: FormGroup;

  constructor(private fb: FormBuilder,private translate: TranslateService) {
    this.memberForm = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(99)]],
      fonction: ['',[Validators.required]],
      email: ['', [Validators.email]],
      phone: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
      mobile: ['', [Validators.pattern(/^(?:\d{2}[ .-]?){4}\d{2}$/)]],
    });

    this.memberForm.markAllAsTouched();
  }

  isFonctionSelected: boolean = false;

  checkSelection(event: Event, selectElement: HTMLSelectElement) {
    this.isFonctionSelected = false; // Vérifie si une option est sélectionnée

    // Retire le focus après la sélection
    setTimeout(() => {
      selectElement.blur();
    }, 100); // Délai pour assurer la sélection avant le blur
  }


  ngOnChanges(changes: SimpleChanges) {
    if (changes['membre'] && changes['membre'].currentValue) {
      this.populateMemberForm(this.membre);
    }
    this.memberForm.valueChanges.subscribe(value => {
      this.memberUpdated.emit(value);
    });
    this.translate
        .get('menuProfilEnfant.popupScolarite.memberForm.optionsFonction')
        .subscribe((options: { [key: string]: string }) => {
          this.fonctionKeys = Object.keys(options).filter(key => key !== 'selectPlaceholder');
        });
  }

  populateMemberForm(membre: any) {
    this.memberForm.patchValue(membre);
  }

  removeMember() {
    this.memberRemoved.emit();
  }
}
