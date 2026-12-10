import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';


export interface DocumentResponse{
    id: number;
    patientId: number;
    fileName: number;
    contentType: string;
    fileSize: number;
    status: string;
    ocrConfidence: number | null;
    uploadedAt: string;
}

@Injectable({
    providedIn: 'root'
})

export class Document{

    private apiUrl = environment.apiUrl + '/api/patients';

    constructor(private http: HttpClient){}

    upload(patientId: number, file: File){
        const formData = new FormData();
        formData.append('file', file);
        return this.http.post<DocumentResponse>(`${this.apiUrl}/${patientId}/documents`, formData);
    }

    ask(patientId: number, question:string){
        return this.http.get<{ answer: string }>(`${this.apiUrl}/${patientId}/documents/ask`, {
            params: { question }
        });
    }
}