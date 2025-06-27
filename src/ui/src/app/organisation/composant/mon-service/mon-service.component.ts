// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { Component } from '@angular/core';
import {UtilsService} from "../../../shared";
import {RefreshService} from "../../service/refresh.service";
import {PopupAddUpdateEducaComponent} from "../popup-add-update-educa/popup-add-update-educa.component";
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";

@Component({
  selector: 'app-mon-service',
  templateUrl: './mon-service.component.html',
  styleUrl: './mon-service.component.scss'
})
export class MonServiceComponent {
  showButton: boolean = true;
  constructor(private utilsService: UtilsService,private refreshService: RefreshService,
      private modalService: NgbModal) {
  }
  ngOnInit() {
    this.refreshService.getCurrentUrl().subscribe(url => {
      this.showButton = !url.includes('/list-enfants');
    });

    this.utilsService.showSpinner();
    setTimeout(() => {
      this.refreshService.triggerRefresh();
      this.utilsService.hideSpinner();
    }, 1000);
  }
  openAddAssistantModal(){
    const modalRef = this.modalService.open(PopupAddUpdateEducaComponent, { size: 'lg', centered: true, backdrop: 'static' });
    modalRef.result.then(
        (updatedData) => {
          if (updatedData) {
            setTimeout(() => {
              location.reload();
            }, 1000);
          }
        },
        (reason) => {}
    );

  }

}
