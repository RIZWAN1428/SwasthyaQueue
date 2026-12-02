import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Document } from '../../services/document';

@Component({
  selector: 'app-patient-documents',
  imports: [FormsModule],
  templateUrl: './patient-documents.html',
  styleUrl: './patient-documents.scss',
})
export class PatientDocuments {

    //Trust me, this will get its value later.
    patientId!: number;
    selectedFile: File | null = null;
    //signal used for values that change and need to update the UI automatically.
    uploading = signal(false);
    uploadMessage = signal('')
    uploadError = signal('')

    question = '';
    asking = signal(false);
    answer = signal('');

    constructor(
      //asking Angular to give us these two things,
      //gives access to the current URL info (like the patientId param)
      private route: ActivatedRoute,
      //custom service that handles API calls for documents (upload, ask questions, etc.)
      private documentService: Document
    ){
      this.patientId = Number(this.route.snapshot.paramMap.get('patientId'));
    }

    onFileSelected(event: Event){
      const input = event.target as HTMLInputElement;
      if(input.files && input.files.length > 0){
        this.selectedFile = input.files[0];
      }
    }

    uploadFile(){
      if(!this.selectedFile) return;

      this.uploading.set(true);
      this.uploadMessage.set('');
      this.uploadError.set('');

      this.documentService.upload(this.patientId, this.selectedFile).subscribe({
        next: (response) => {
          this.uploading.set(false);
          this.uploadMessage.set(`Uploaded "${response.fileName}" — OCR status: ${response.status}`);
          this.selectedFile = null;
        },
        error: (err) => {
          this.uploading.set(false);
          this.uploadError.set(err.error?.error || 'Upload failed.');
        },
      });
    }

    askQuestion(){
      if(!this.question.trim()) return;

      this.asking.set(true);
      this.answer.set('');

      this.documentService.ask(this.patientId, this.question).subscribe({
        next: (response) => {
            this.asking.set(false);
            this.answer.set(response.answer);
        },
        error: () => {
        this.asking.set(false);
        this.answer.set('Failed to get answer. Make sure documents are uploaded first.');
      },
      });
    }

}
