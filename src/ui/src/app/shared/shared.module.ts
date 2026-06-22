// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { TranslateModule } from '@ngx-translate/core';
import { ReplaceNullWithDashPipe } from './pipes/empty-pipe';
import { NgxSpinnerModule } from 'ngx-spinner';
import { SpinnerComponent } from './component/spinner/spinner.component';
import { ToastContainerComponent } from './component/toast/toast-container.component';
import { AlertComponent } from './component/alert/alert.component';
import { DragAndDropDirective } from './directive/drag-and-drop.directive';
import { TruncateTextPipe } from "./truncate-text.pipe/truncate-text.pipe";
import { DatePickerRangeComponent } from './component/date-picker-range/date-picker-range.component';
import { ProgressComponent } from './component/progress/progress.component';
import { DatePickerComponent } from './component/date-picker/date-picker.component';
import { DateCustomPipe } from './pipes/date-pipe';
import { FileUploadComponent } from './component/file-upload/file-upload.component';
import { MultipleFilesUploadComponent } from './component/multiple-files-upload/multiple-files-upload.component';
import { NgSelectModule } from '@ng-select/ng-select';
import { TimePickerComponent } from './component/time-picker/time-picker.component';
import { ClickOutsideDirective } from './directive/click-outside.directive';
import { HeaderImageComponent } from './component/header-image/header-image.component';
import { HeaderTitleComponent } from './component/header-title/header-title.component';
import { TrackClickDirective } from './directives/track-click.directive';
import { AdminDepartmentPickerComponent } from './component/department-picker/department-picker.component';
import { NgbdSortableHeader } from './directive/sortable.directive';
import { PrivacyReminderComponent } from './component/privacy-reminder/privacy-reminder.component';
import { InfoMessageComponent } from './component/info-message/info-message.component';
import { VerticalTabComponent } from './component/vertical-tab/vertical-tab.component';
import {TableComponent} from "./component/table/table.component";
import { LinkComponent } from './component/link/link.component';
import { TagComponent } from './component/tag/tag.component';
import { PicklistComponent } from './component/picklist/picklist.component';

@NgModule({
  declarations: [
    ReplaceNullWithDashPipe,
    TruncateTextPipe,
    SpinnerComponent,
    ToastContainerComponent,
    ProgressComponent,
    AdminDepartmentPickerComponent,
    AlertComponent,
    DragAndDropDirective,
    DatePickerRangeComponent,
    DatePickerComponent,
    LinkComponent,
    TagComponent,
    DateCustomPipe,
    FileUploadComponent,
    MultipleFilesUploadComponent,
    NgbdSortableHeader,
    TimePickerComponent,
    ClickOutsideDirective,
    HeaderImageComponent,
    HeaderTitleComponent,
    PrivacyReminderComponent,
    InfoMessageComponent,
    PicklistComponent,
    VerticalTabComponent,
    TableComponent,
    TrackClickDirective
  ],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    NgxSpinnerModule,
    ReactiveFormsModule,
    TranslateModule,
    NgSelectModule,
    NgbModule
  ],
  exports: [
    CommonModule,
    FormsModule,
    LinkComponent,
    RouterModule,
    PicklistComponent,
    ReactiveFormsModule,
    TagComponent,
    AdminDepartmentPickerComponent,
    TranslateModule,
    SpinnerComponent,
    NgbModule,
    NgbdSortableHeader,
    ReplaceNullWithDashPipe,
    ToastContainerComponent,
    AlertComponent,
    DragAndDropDirective,
    TruncateTextPipe,
    TimePickerComponent,
    ProgressComponent,
    DatePickerRangeComponent,
    DatePickerComponent,
    DateCustomPipe,
    FileUploadComponent,
    MultipleFilesUploadComponent,
    NgSelectModule,
    ClickOutsideDirective,
    HeaderImageComponent,
    HeaderTitleComponent,
    PrivacyReminderComponent,
    InfoMessageComponent,
    VerticalTabComponent,
    TableComponent,
    TrackClickDirective
  ]
})
export class SharedModule { }
