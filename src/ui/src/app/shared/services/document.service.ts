// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

import { HttpClient, HttpErrorResponse, HttpEvent, HttpParams, HttpRequest, HttpResponse } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { EnvService } from "./env.service";
import { DocumentDto } from "../models/document-dto";
import { catchError, Observable, throwError } from "rxjs";
import { FileUploadDto } from "../models/file-upload-dto";
import { SouvenirsByYearDto } from "../models/souvenirs-by-year-dto";
import ExifReader from 'exifreader';
import { parse } from 'date-fns';
import { SecurityService } from '../../../security/service/oauth-security.service';
import { ChildService } from "src/app/child/service/child.service";
import {QuotaDto} from "../models/quotaDto";

@Injectable({
  providedIn: 'root'
})
export class DocumentService {
 
  private readonly URI;

  constructor(
    private http: HttpClient,
    private securityService: SecurityService,
    private childService : ChildService,
    private env: EnvService) {
    this.URI = `${this.env.apiUrl}/document`;
  }

  getDocumentsByCategory(): Observable<DocumentDto[]> {
    return this.http.get<DocumentDto[]>(`${this.URI}/list-by-category`);
  }

  getAlbumsSouvenir(): Observable<DocumentDto[]> {
    return this.http.get<DocumentDto[]>(`${this.URI}/souvenir/list-albums`);
  }

  getAllSouvenirs() : Observable<SouvenirsByYearDto[]>{
    return this.http.get<SouvenirsByYearDto[]>(`${this.URI}/souvenir/list-by-year`);
  }

  getSouvenirsByAlbum(albumName : string) : Observable<DocumentDto[]>{
    const params = new HttpParams().set('albumName', albumName);
    return this.http.get<DocumentDto[]>(`${this.URI}/souvenir/list-by-album`, {params});
  }

  createAlbumSouvenir(albumName: string) {
    return this.http.post(`${this.URI}/souvenir/create-album`, { name: albumName })
    .pipe(
      catchError((error) => {
        if (error.status === 409) {
          return throwError(() => new Error('Conflict: album already existing'));
        }
        return throwError(() => error);
      })
    );
  }
  
  getImagePreview(fileId: string, width: number, height : number) :  Observable<Blob>{
    return this.http.post<Blob>(`${this.URI}/souvenir/preview`, { 'fileId': fileId, 'width': width, 'height': height }, 
      { responseType: 'blob' as 'json'});
  }

  moveSouvenirsToAlbum(selectedSouvenirsPaths: string[], albumName: string) : Observable<Object>{
    return this.http.post(`${this.URI}/souvenir/move-list`, { 'albumName': albumName, 'souvenirsPaths': selectedSouvenirsPaths });
  }
  
  updateSouvenirInfo(souvenir: DocumentDto) : Observable<Object>{
    return this.http.post(`${this.URI}/souvenir/update-info`, souvenir);
  }

  getSouvenirContent(albumName: string, souvenirName: string) : Observable<Blob>{
    const params = new HttpParams()
    .set('albumName', albumName)
    .set('souvenirName', souvenirName);
    return this.http.get<Blob>(`${this.URI}/souvenir/content`,
       { responseType: 'blob' as 'json', params: params });
  }

  getSouvenirInfo(albumName: string, souvenirName: string) : Observable<DocumentDto>{
    const params = new HttpParams()
    .set('albumName', albumName)
    .set('souvenirName', souvenirName);
    return this.http.get<DocumentDto>(`${this.URI}/souvenir`, {params});
  }

  download(path: string): Observable<HttpResponse<Blob>> {
    return this.http.post<Blob>(`${this.URI}/file/download`, { 'path': path }, { observe: 'response', responseType: 'blob' as 'json' });
  }

  downloadBig(path: string): void {
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = `${this.URI}/file/streaming-download`;
    form.style.display = 'none'; 

    this.addValueToForm(form, 'nextcloudToken', this.securityService.getConnectedUser().nextcloudToken);
    this.addValueToForm(form, 'childId', this.childService.getSelectedChidId().toString());
    this.addValueToForm(form, 'access_token', this.securityService.getAccessToken());
    this.addValueToForm(form, 'path', path);

    document.body.appendChild(form);
    form.submit();
    document.body.removeChild(form);
  }

  private addValueToForm(form : HTMLFormElement, name : string, value : string){
    const nextcloudTokenInput = document.createElement('input');
    nextcloudTokenInput.type = 'hidden';
    nextcloudTokenInput.name = name;
    nextcloudTokenInput.value = value;
    form.appendChild(nextcloudTokenInput);
  }

  createFolders(path: string) {
    return this.http.post(`${this.URI}/folders/create`, { 'path': path });
  }

  move(srcDocument: DocumentDto, destDocument: DocumentDto) : Observable<Object> {
    return this.http.post(`${this.URI}/file/move`, { 'sourceFilePath': srcDocument.path, 'destinationFolderPath': destDocument.path});
  }

  deleteFolderContent(path: string): Observable<Object> {
    return this.http.post(`${this.URI}/folders/delete-content`, { 'path': path });
  }
  
  deleteFolderSkipNotExists(path: string): Observable<Object> {
    return this.http.post(`${this.URI}/folders/delete`, { 'path': path , 'skipAlreadyExists' : true});
  }

  deleteFile(path: string): Observable<Object> {
    return this.http.post(`${this.URI}/file/delete`, { 'path': path , 'skipAlreadyExists' : true});
  }

  rename(path: string, newName: string): Observable<Object> {
    return this.http.post(`${this.URI}/rename`, { 'path': path , 'newName' : newName});
  }

  uploadDocument(file: FileUploadDto, path : string): Observable<HttpEvent<{}>> {
    return this.upload(file, path, "document");
  }

  getFavoriteSouvenirs() : Observable<DocumentDto[]>{
    return this.http.get<DocumentDto[]>(`${this.URI}/souvenir/list-favorites`);
  }

  public getLastDocuments(): Observable<DocumentDto[]> {
    return this.http.get<DocumentDto[]>(`${this.URI}/list-last`);
  }

  uploadSouvenir(file: FileUploadDto, path : string): Observable<HttpEvent<{}>> {
    return this.upload(file, path, "souvenir");
  }

  private upload(file: FileUploadDto, path : string, type : string): Observable<HttpEvent<{}>> {
    const data: FormData = new FormData();
    data.append('file', file.content);
    data.append('path', path);
    if (file.souvenirOriginalDate) { 
      data.append('souvenirOriginalDate', file.souvenirOriginalDate.toISOString());
    }
    if (file.souvenirDescription) { 
      data.append('souvenirDescription', file.souvenirDescription);
    }
    if (file.souvenirPlace) { 
      data.append('souvenirPlace', file.souvenirPlace);
    }
    if (file.souvenirName) { 
      data.append('souvenirName', file.souvenirName);
    }
    const newRequest = new HttpRequest('POST', `${this.URI}/file/upload/${type}`, data, {
      reportProgress: true,
      responseType: 'text'
    });
    return this.http.request(newRequest).pipe(
      catchError((error) => this.handleError(error, file))
    );;
  }

  loadPreview(file: DocumentDto) {
    if (!file.previewLoaded) {
      file.previewLoaded = true;
      const documentFileId = file.fileId;
      const imgElement = document.getElementById(`img_album_${documentFileId}`) as HTMLImageElement;
      this.getImagePreview(documentFileId, imgElement.width, imgElement.height)
        .subscribe({
          next: (blobPreview) => {
            file.previewUrl = URL.createObjectURL(blobPreview);
          },
          error: (error) => {
            console.error("Error while loading image preview for file=" + documentFileId, error);
          },
        });
    }
  }

  private handleError(error: HttpErrorResponse, file: FileUploadDto): Observable<never> {
    if (error.status === 415) {
      console.error("Erreur 415 : Type de fichier non supporté.");
      return throwError(() => new Error(`Le type du fichier "${file.name}" n'est pas supporté, merci d'utiliser un des types suivants : PNG, JPG ou PDF.`));
    }
    return throwError(() => new Error(`Une erreur est survenue lors de l'upload du fichier "${file.name}".`));
  }

  parseExifDate(dateString) {
    const formatString = 'yyyy:MM:dd HH:mm:ss';
    return parse(dateString, formatString, new Date());
  }

  extractMetadata(file: File): Promise<Date> {
    return ExifReader.load(file).then((tags) => {
        if (tags['DateTimeOriginal']) {
          const imageDate = tags['DateTimeOriginal'].description;
          return this.parseExifDate(imageDate);
        } else {
          return null;
        }
      })
      .catch((error) => {
        console.error("Error while extracting metadata from file", error);
        return null;
      });
  }

  cloneFileChangeName(file: File, newFileName: string): File {
    return new File([file], newFileName, { type: file.type });
  }

  
  buildDownloadFileName(response: HttpResponse<Blob>, document: DocumentDto) {
    const contentDisposition = response.headers.get('content-disposition');
    if (contentDisposition) {
      return this.extraireNomFichier(contentDisposition);
    } else {
      return document.is_directory ? document.name + ".zip" : document.name;
    }
  }

  private extraireNomFichier(contentDisposition: string): string | null {
    const regex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/;
    const matches = regex.exec(contentDisposition);
    if (matches != null && matches[1]) {
      return matches[1].replace(/['"]/g, '');
    }
    return null;
  }

  getStorageInfos(): Observable<QuotaDto> {
    return this.http.get<QuotaDto>(`${this.URI}/file/get-quota-infos`);
  }
}