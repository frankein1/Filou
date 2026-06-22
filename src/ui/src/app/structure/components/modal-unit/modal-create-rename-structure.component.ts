// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, ViewChild } from "@angular/core";
import { NgbActiveModal } from "@ng-bootstrap/ng-bootstrap";
import { AlertComponent } from "src/app/shared/component/alert/alert.component";
import { Structure } from "src/app/shared/models/structure-dto";
import { StructureService } from "../../service/structure.service";
import { Child } from "src/app/shared/models/user";

@Component({
  selector: "app-modal-create-rename-structure",
  templateUrl: "./modal-create-rename-structure.component.html",
  styleUrls: ["./modal-create-rename-structure.component.scss"],
})
export class ModalCreateUpdateStructureComponent {

  @ViewChild(AlertComponent) alertComponent!: AlertComponent;
  onGoing = false;
  structure: Structure;
  newStructureName: string;
  childrenList : Child[];
  selectedChildrenList : Child[] = [];
  isCreation = true;

  constructor(
    private structureService: StructureService,
    private activeModal: NgbActiveModal
  ) {}

  createOrRenameStructure() {
    if (!this.isNameValid()) {
      return;
    }
    this.onGoing = true;
    if (this.isCreation) {
      this.createStructure();
    } else {
      this.updateStructure();
    }
  }

  setOriginalStructure(structure: Structure) {
    this.structure = structure;
    this.newStructureName = structure.name;
    this.isCreation = false;
    this.structureService.getChildOfStructure(this.structure.id).subscribe(childrenList => {
          this.selectedChildrenList = childrenList;
          this.selectedChildrenList.forEach(child => {
              child.name = child.person.firstAndLastName;
              this.childrenList = this.childrenList.filter(c => c.childId !== child.childId);
          });
    });
  }

  updateStructure() {
    this.structureService
      .updateStructureUnit(this.structure, this.newStructureName, this.selectedChildrenList)
      .subscribe({
        next: () => this.activeModal.close(this.structure),
        error: (err) => {
          this.onGoing = false;
          this.alertComponent.showAlert("warning","Impossible de créer le service");
        },
      });
  }

  createStructure() {
    this.structureService.createStructureUnit(this.structure, this.newStructureName, this.selectedChildrenList).subscribe({
      next: (structure : Structure) => this.activeModal.close(structure),
      error: (err) => {
        this.onGoing = false;
        this.alertComponent.showAlert("warning", "Impossible de créer le service");
      },
    });
  }

  get isButtonDisabled(): boolean {
    return (
      this.onGoing ||
      !this.newStructureName ||
      this.newStructureName.length === 0
    );
  }

  isNameValid(): boolean {
    if (!this.newStructureName || this.newStructureName.length == 0) {
      this.alertComponent.showAlert("warning", "Le nom ne doit pas être vide");
      return false;
    }
    if (this.newStructureName.length > 100) {
      this.alertComponent.showAlert("warning", "Le nom ne doit pas faire plus de 100 caractères");
      return false;
    }
    return true;
  }

  close() {
    this.activeModal.dismiss();
  }
}
