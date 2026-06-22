// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import {Component, Input, OnChanges, OnInit, Output, SimpleChanges} from '@angular/core';
import {
    sortedByHeader, TableCell,
    TableInformations,
    TableRow
} from "./enums/table-informations";
import {LinkLogo, LinkSize, LinkVariant} from "../../constants/link.enum";
import {UtilsService} from "../../services/utils.service";

@Component({
  selector: 'app-table',
  templateUrl: './table.component.html',
  styleUrl: './table.component.scss'
})
export class TableComponent implements OnInit, OnChanges {
    @Input() tableContent: TableInformations;
    @Input() enablePagination: boolean = false;
    @Input() enableRowSelection: boolean = false;
    @Input() enableSearch: boolean;
    @Input() searchingBy: string[] = [];
    @Input() itemPerPage: number = 10;

    @Output() multiRowSelection: TableRow[] = [];

    selectedRow: TableRow = null;
    rowsToShow: TableRow[] = [];
    searchingElementsToShow: TableRow[] = [];
    searchQuery: string = '';
    sortedByHeader: sortedByHeader = null;

    //PAGINATION INFORMATION
    currentPage: number;
    totalPages: number;
    totalItems: number;
    hasNextPage: boolean;
    hasPreviousPage: boolean;
    lowerCurrentPageElementIndex: number;
    upperCurrentPageIndex: number;
    paginationRange: (number | string)[] = [];

    constructor() {}

    ngOnChanges(changes: SimpleChanges) {
        if (changes['tableContent']) {
            this.ngOnInit();
            if (this.searchQuery) {
                this.search(this.searchQuery)
            }
        }
    }
  
    ngOnInit() {
        if(this.checkTableInformations()){
            this.rowsToShow = this.tableContent.rowElements;
            this.computePagination();
        }

        document.addEventListener("click", click => {
            if (!(click.target as HTMLElement).closest('tr')) {
                this.selectedRow = null;
            }
        });
    }

    checkTableInformations(): boolean {
        if(this.tableContent === undefined || this.tableContent === null) {
            console.error('Table Informations is not defined or null.');
            return false;
        }
        if(this.tableContent.header.headers.length === 0) {
            console.error('Table Informations is not consistent: headers cannot be empty.');
            return false;
        }
        if(this.tableContent.rowElements.length === 0) {
            console.error('Table Informations is not consistent: row elements cannot be empty.');
            return false;
        }
        return true;
    }

    search(searchTerm: string): void {
        this.currentPage = 1; // Reset to the first page on new search
        if (!searchTerm) {
            this.searchingElementsToShow = null;
            this.searchQuery = '';
            this.computePagination();
            return;
        }

        const lowerCaseSearchTerm = searchTerm.toLowerCase();
        this.searchQuery = lowerCaseSearchTerm;

        // 🔹 Fonction utilitaire pour obtenir la valeur à comparer
        const getSearchableValue = (cell: TableCell): string => {
            if (typeof cell.value === 'string') {
                return cell.value.toLowerCase();
            }
            return (cell.valueForSearch ?? '').toLowerCase();
        };

        // SEARCHING ON SPECIFIC COLUMN IF INDEX IS PROVIDED
        if (this.searchingBy && this.searchingBy.length > 0) {
            const columnsIndexToSearch: number[] = this.getSearchColumnIndex();
            const resultSet = new Set<TableRow>();

            columnsIndexToSearch.forEach(index => {
                this.tableContent.rowElements.forEach(row => {
                    const cell = row.cells[index];
                    if (getSearchableValue(cell).includes(lowerCaseSearchTerm)) {
                        resultSet.add(row);
                    }
                });
            });

            this.searchingElementsToShow = Array.from(resultSet);
        }
        // SEARCHING ON ALL COLUMNS
        else {
            this.searchingElementsToShow = this.tableContent.rowElements.filter(row =>
                row.cells.some(cell => getSearchableValue(cell).includes(lowerCaseSearchTerm))
            );
        }

        this.computePagination();
    }


    sortBy(headerKey: string) {
        if (!this.tableContent || !this.tableContent.rowElements || this.tableContent.rowElements.length === 0) {
            return;
        }

        const header = this.tableContent.header.headers.find(h => h.key === headerKey);
        if (!header || !header.isSortable) {
            return;
        }

        if (this.sortedByHeader !== null && header === this.sortedByHeader.header) {
            // Si déjà trié sur ce header, on inverse l'ordre
            this.sortedByHeader.isAscending = !this.sortedByHeader.isAscending;
        } else {
            this.sortedByHeader = new sortedByHeader();
            this.sortedByHeader.header = header;
            this.sortedByHeader.isAscending = true;
        }

        const idx = this.tableContent.header.headers.indexOf(header);

        const getComparableValue = (cell: TableCell): string => {
            return typeof cell.value === 'string' ? cell.value : cell.valueForSearch ?? '';
        };

        const comparator = (a: TableRow, b: TableRow) => {
            const aValue = getComparableValue(a.cells[idx]);
            const bValue = getComparableValue(b.cells[idx]);
            return this.sortedByHeader.isAscending
                ? aValue.localeCompare(bValue)
                : bValue.localeCompare(aValue);
        };

        if (!this.isEmptyQuery()) {
            this.searchingElementsToShow.sort(comparator);
            this.rowsToShow = this.searchingElementsToShow;
        } else {
            this.tableContent.rowElements.sort(comparator);
        }

        this.computePagination();
    }


    getSearchColumnSentence(): string {
        if(!this.enableSearch){
            return 'Recherche désactivée';
        }
        const sentence = 'Rechercher par ';
        if(this.searchingBy.length === 1) {
            return sentence.concat(this.getColumnLabelByKey(this.searchingBy[0]));
        }
        else if (this.searchingBy.length > 1) {
            const labels = this.searchingBy.map(key => this.getColumnLabelByKey(key)).filter(label => label);
            return labels.length > 0 ? sentence.concat(labels.join(', ')) : sentence.concat('Toutes les colonnes');
        }
    }

    getSearchColumnKey(): string[] {
        return this.tableContent.header.headers.filter(header => this.searchingBy.includes(header.key)).map(match => match.key);
    }

    getSearchColumnIndex(): number[] {
        const columnsLabelToSearch = this.getSearchColumnKey();
        return this.tableContent.header.headers
            .map((header, index) => columnsLabelToSearch.includes(header.key) ? index : -1)
            .filter(index => index !== -1);
    }

    getColumnLabelByKey(key: string): string {
        if (this.tableContent && this.tableContent.header) {
            const header = this.tableContent.header.headers.find(h => h.key === key);
            return header ? header.label : null;
        }
        return null;
    }

    clearSearch(){
        this.searchQuery = '';
        this.computePagination();
    }

    computePagination() {
        if(!this.enablePagination){
            this.rowsToShow = !this.isEmptyQuery() ? this.searchingElementsToShow : this.tableContent.rowElements;
            return;
        }
        // Initialize pagination variables
        if(!this.currentPage){
            this.currentPage = 1;
        }
        this.totalItems = !this.isEmptyQuery() ? this.searchingElementsToShow.length : this.tableContent.rowElements.length;
        this.totalPages = Math.ceil(this.totalItems / this.itemPerPage);
        this.hasNextPage = this.currentPage < this.totalPages;
        this.hasPreviousPage = this.currentPage - 1 > 0;
        const sliceStart = (this.currentPage - 1) * this.itemPerPage;
        this.rowsToShow = !this.isEmptyQuery() ?
            this.searchingElementsToShow.slice(sliceStart, sliceStart + this.itemPerPage) :
            this.tableContent.rowElements.slice(sliceStart, sliceStart + this.itemPerPage);
        this.lowerCurrentPageElementIndex = (this.currentPage - 1) * this.itemPerPage;
        this.upperCurrentPageIndex = (this.itemPerPage * this.currentPage) > this.totalItems ? this.totalItems : (this.itemPerPage * this.currentPage);

        this.setPaginationRange();
    }

    setPaginationRange(): void {
        const totalPagesToShow = 8;
        const range: (number | string)[] = [];

        if (this.totalPages <= totalPagesToShow) {
            this.paginationRange = Array.from({ length: this.totalPages }, (_, i) => i + 1);
            return;
        }

        const showStart = this.currentPage <= 4;
        const showEnd = this.currentPage >= this.totalPages - 3;
        const showMiddle = !showStart && !showEnd;

        range.push(1, 2);

        if (showStart) {
            range.push(3, 4, 5, "...");
        } else if (showMiddle) {
            range.push("...", this.currentPage - 1, this.currentPage, this.currentPage + 1, "...");
        } else if (showEnd) {
            range.push("...", this.totalPages - 4, this.totalPages - 3, this.totalPages - 2);
        }

        range.push(this.totalPages - 1, this.totalPages);

        this.paginationRange = range;
    }

    navigateToPage(page: any) {
        if(this.totalPages === 1){return;}
        if(typeof page === 'string' && page === '...') {
            return; // Ignore ellipsis
        }
        if (page < 1) {
            this.currentPage = 0;
        } else if (page > this.totalPages) {
            this.currentPage = this.totalPages - 1;
        }
        else{
            this.currentPage = page;
        }
        this.computePagination();
    }

    previousPage() {
        if (this.hasPreviousPage) {
            this.currentPage--;
            this.computePagination();
        }
    }

    nextPage() {
        if (this.hasNextPage) {
            this.currentPage++;
            this.computePagination();
        }
    }

    isDotPage(page: number | string) {
        return typeof page === 'string' && page === '...';
    }

    isEmptyQuery(): boolean {
        if(!this.enableSearch){
            return true; // If search is disabled, consider it empty
        }
        return this.searchQuery === '' || this.searchQuery === null || this.searchQuery === undefined;
    }
    protected readonly LinkVariant = LinkVariant;
    protected readonly LinkSize = LinkSize;
    protected readonly LinkLogo = LinkLogo;
    protected readonly UtilsService = UtilsService;

    toggleSelectAll($event: Event) {
        const isChecked = ($event.target as HTMLInputElement).checked;
        if (isChecked) {
            this.multiRowSelection = [...this.rowsToShow];
        } else {
            this.multiRowSelection = [];
        }
    }

    areAllRowsSelected() {
        return this.rowsToShow.length > 0 && this.rowsToShow.every(row => this.multiRowSelection.includes(row));
    }

    toggleRowSelection(row: TableRow) {
        this.multiRowSelection.push(row);
    }

    isRowSelected(row: TableRow) {
        return this.multiRowSelection.includes(row);
    }
}
