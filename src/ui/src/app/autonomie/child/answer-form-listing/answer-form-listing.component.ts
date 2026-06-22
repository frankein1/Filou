// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, OnInit, TemplateRef, ViewChild} from '@angular/core';
import {AnswerFormDto, AnswerFormStatus, FormLinkDto, UtilsCardDto} from "../../../shared/models/thematic-sheet-dto";
import {FormsService} from "../../../shared/services/FormsService";
import {AnswerService} from "../service/answer_service";
import {FormLinkService} from "../../../shared/services/form-link.service";
import {AuthentificationService} from 'src/app/shared';
import {NavigationEnum} from "../../../shared/constants/navigation.enum";
import {NavigationService} from "../../../shared/services/navigation.service";
import {LinkSize, LinkVariant} from "../../../shared/constants/link.enum";
import {TableInformations, TableRow} from "../../../shared/component/table/enums/table-informations";

@Component({
  selector: 'app-autonomie',
  templateUrl: './answer-form-listing.component.html',
  styleUrl: './answer-form-listing.component.scss'
})
export class AnswerFormListingComponent implements OnInit{
  @ViewChild('formStatusCell', { static: true }) formStatusCell!: TemplateRef<any>;

  formsToAnswer: AnswerFormDto[];
  cardsToShow: UtilsCardDto[];

  autonomyTableContent: TableInformations = null;

  constructor(
      private formsService: FormsService,
      private answerService: AnswerService,
      private formLinkService: FormLinkService,
      private authentificationService: AuthentificationService,
      private navigationService: NavigationService
  ) {
  }


  ngOnInit(){
    this.formsToAnswer = [];
    this.getFormsToAnswer();
    this.formLinkService.getLastAnswersUrls().subscribe((cardsFromBack) => {
      this.cardsToShow = cardsFromBack !== null ? cardsFromBack : null;
    });
  }

  getFormsToAnswer() {
    // Get all forms from the API
    this.formsService.getFormsToAnswer().subscribe((formsAnswer: AnswerFormDto[]) => {
      formsAnswer.forEach(forms =>{
        if(forms.startedDate !== null){forms.startedDate = new Date(forms.startedDate);}
        if(forms.endedDate !== null){forms.endedDate = new Date(forms.endedDate);}
        this.formsToAnswer.push(forms);
      });

      this.initAutonomyTable();
    });
  }

  private initAutonomyTable() {
    this.autonomyTableContent = new TableInformations();
    this.autonomyTableContent.header = {
      headers: [
        {
          label: 'Motif du questionnaire',
          key: 'motif',
          isSortable: false
        },
        {
          label: 'Commencé le',
          key: 'startedDate',
          isSortable: false
        },
        {
          label: 'Terminé le',
          key: 'endedDate',
          isSortable: false
        },
        {
          label:'Statut',
          key: 'status',
          isSortable: false,
        }
      ]
    };
    this.autonomyTableContent.rowElements = [];

    this.formsToAnswer.forEach(form => {
      const row = new TableRow();
      row.cells = [];
      row.cells.push({
        value: form.motif
      });
      row.cells.push({
        value: form.startedDate != null ? this.formatDate(form.startedDate) : '-',
      });
      row.cells.push({
        value: form.endedDate != null ? this.formatDate(form.endedDate) : '-',
      });
      row.cells.push({
        value: form,
        cellTemplate: this.formStatusCell,
      });
      this.autonomyTableContent.rowElements.push(row);
    });
  }


  formatDate(input: Date){
    if(input === null){return "-";}
    return  input.toLocaleDateString('fr-FR');
  }

  formatClickableMessage(input: string){
    //TODO: Traduire avec les fr.json / en.json...
    switch (input){
      case AnswerFormStatus.NOT_STARTED: return "Commencer";
      case AnswerFormStatus.STARTED: return "Continuer";
      case AnswerFormStatus.FINISHED: return "Voir";
    }
  }

  onFormClick(formClicked: AnswerFormDto) {
    this.answerService.setAnswerFormId(formClicked.id);
    this.answerService.setFormId(formClicked.formId);

    if (formClicked.status === AnswerFormStatus.NOT_STARTED || formClicked.status === AnswerFormStatus.STARTED) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_INTRO,{
        answerFormId: this.answerService.getAnswerFormId(),
        formId: this.answerService.getFormId()
      })
    } else if (formClicked.status === AnswerFormStatus.FINISHED) {
      this.navigationService.relativeNavigateTo(NavigationEnum.AUTONOMY_WATCH,{
        answerFormId: this.answerService.getAnswerFormId(),
        formId: this.answerService.getFormId()
      });
    }
  }


  onUrlClicked($event: FormLinkDto) {
      this.formLinkService.sendUrlClicked($event).subscribe((url) => {
      });
    }

    userHasPermission(permission: string): boolean {
      return this.authentificationService.userHasPermission(permission);
    }

    isComplete(statut: string): boolean {
      return statut === "FINISHED"
    }

  protected readonly LinkSize = LinkSize;
  protected readonly LinkVariant = LinkVariant;
}
