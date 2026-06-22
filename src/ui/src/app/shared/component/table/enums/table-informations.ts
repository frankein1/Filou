// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {TemplateRef} from "@angular/core";

export class TableInformations{
    header: TableHeader;
    rowElements: TableRow[];
}

export class TableHeader{
    headers: TableHeaderItem[];
    searchLabel?: string;
    action?: TableAction;
}

export class TableHeaderItem{
    label: string;
    key: string;
    isSortable: boolean;
}

export class TableRow{
    cells: TableCell[];
}

export class TableCell{
    value?: any;
    valueForSearch?: string;
    cellTemplate?: TemplateRef<any>;
}

export class TableAction{
    id?: string
    label?: string;
    action?: () => void;
    isEnabled?: boolean;
}

export class sortedByHeader {
    header: TableHeaderItem;
    isAscending: boolean;
}