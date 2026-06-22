// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component, Input } from "@angular/core";

@Component({
  selector: "app-picklist",
  templateUrl: "./picklist.component.html",
  styleUrls: ["./picklist.component.scss"],
})
export class PicklistComponent {
  @Input() source: any[] = [];
  @Input() target: any[] = [];
  @Input() labelKey: string = "name";

  sourceSearch: string = "";
  targetSearch: string = "";

  sourceSelected = new Set<any>();
  targetSelected = new Set<any>();

  toggleSelect(item: any, side: "source" | "target") {
    const set = side === "source" ? this.sourceSelected : this.targetSelected;
    set.has(item) ? set.delete(item) : set.add(item);
  }

  get filteredSource() {
    return this.source.filter((item) =>
      item[this.labelKey] && item[this.labelKey]
        .toLowerCase()
        .includes(this.sourceSearch.toLowerCase())
    );
  }

  get filteredTarget() {
    return this.target.filter((item) =>
      item[this.labelKey] && item[this.labelKey]
        .toLowerCase()
        .includes(this.targetSearch.toLowerCase())
    );
  }

  moveSelectedToTarget() {
    if (this.sourceSelected.size === 0) return;
    const toMove: any[] = [];
    for (let i = this.source.length - 1; i >= 0; i--) {
      const item = this.source[i];
      if (this.sourceSelected.has(item)) {
        toMove.push(item);
        this.source.splice(i, 1);
      }
    }
    this.target.push(...toMove.reverse());
    this.sourceSelected.clear();
  }

  moveSelectedToSource() {
    if (this.targetSelected.size === 0) return;
    const toMove: any[] = [];
    for (let i = this.target.length - 1; i >= 0; i--) {
      const item = this.target[i];
      if (this.targetSelected.has(item)) {
        toMove.push(item);
        this.target.splice(i, 1);
      }
    }
    this.source.push(...toMove.reverse());
    this.targetSelected.clear();
  }

  moveAllToTarget() {
    if (this.source.length === 0) return;
    this.target.push(...this.source);
    this.source.length = 0; 
    this.sourceSelected.clear();
  }

  moveAllToSource() {
    if (this.target.length === 0) return;
    this.source.push(...this.target);
    this.target.length = 0; 
    this.targetSelected.clear();
  }

  moveOneToTarget(item: any) {
    const i = this.source.indexOf(item);
    if (i > -1) {
      this.source.splice(i, 1);
      this.target.push(item);
    }
    this.sourceSelected.delete(item);
  }

  moveOneToSource(item: any) {
    const i = this.target.indexOf(item);
    if (i > -1) {
      this.target.splice(i, 1);
      this.source.push(item);
    }
    this.targetSelected.delete(item);
  }
}
