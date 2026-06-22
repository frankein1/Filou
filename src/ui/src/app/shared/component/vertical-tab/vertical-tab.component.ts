// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {AfterViewInit, Component, EventEmitter, Input, OnChanges, OnInit, Output} from '@angular/core';
import {VerticalTabElement} from "./vertical-tab-dto";
import {NgbDropdown} from "@ng-bootstrap/ng-bootstrap";
import {UtilsService} from "../../services/utils.service";

@Component({
  selector: 'app-vertical-tab',
  templateUrl: './vertical-tab.component.html',
  styleUrl: './vertical-tab.component.scss'
})
export class VerticalTabComponent implements AfterViewInit, OnChanges {
  @Input() tabs: VerticalTabElement[] = [];
  @Input() activeTab: string = '';

  @Output() tabChangeEvent: EventEmitter<VerticalTabElement> = new EventEmitter();

  //Mobile version
  dropdownTitle: string;
  dropdownList: VerticalTabElement[] = [];

  ngAfterViewInit() {
    this.activeTab = this.tabs.length > 0 ? this.tabs[0].value : '';
    this.dropdownTitle = this.tabs.length > 0 ? this.tabs[0].label : '';
  }

  ngOnChanges() {
    if (this.tabs.length > 0) {
      if(UtilsService.isEmptyString(this.activeTab)){
        this.activeTab = this.tabs[0].value;
        this.dropdownTitle = this.tabs[0].label;
      }
      else{
        this.dropdownTitle = this.tabs[this.tabs.findIndex(tab => tab.value === this.activeTab)].label;
      }
    }
    this.dropdownList = [];
    this.dropdownList = this.tabs.map(tab => ({
      label: tab.label,
      value: tab.value,
      disabled: tab.disabled
    }));
  }

  selectTab(tab: VerticalTabElement, dropdown?: NgbDropdown) {
    if (this.activeTab !== tab.value) {
      this.activeTab = tab.value;
      this.dropdownTitle = tab.label;
      if (dropdown) {
        dropdown.close();
      }
      this.tabChangeEvent.emit(tab);
    }
  }
}
