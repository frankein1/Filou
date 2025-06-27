// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component} from '@angular/core';
import {UtilsService} from "../../../shared";
import {RefreshService} from "../../service/refresh.service";
import {NgbModal} from "@ng-bootstrap/ng-bootstrap";
import {PopupAddUpdateEducaComponent} from "../popup-add-update-educa/popup-add-update-educa.component";

@Component({
    selector: 'app-mon-structure',
    templateUrl: './mon-structure.component.html',
    styleUrl: './mon-structure.component.scss'
})
export class MonStructureComponent {
    showButton: boolean = true;
    constructor(private utilsService: UtilsService, private refreshService: RefreshService, private modalService: NgbModal) {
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

    openAddEducateurModal() {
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
