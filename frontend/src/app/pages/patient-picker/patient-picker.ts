import { Component, OnInit, signal } from '@angular/core';
import { Patient, PatientResponse } from '../../services/patient';
import { Router } from '@angular/router';

@Component({
  selector: 'app-patient-picker',
  imports: [],
  templateUrl: './patient-picker.html',
  styleUrl: './patient-picker.scss',
})
export class PatientPicker implements OnInit {

   searchTerm = '';
   filteredPatients = signal<PatientResponse[]>([]);
   patients = signal<PatientResponse[]>([]);

    constructor(
    private patientService: Patient,
    private router: Router
  ) {}

  ngOnInit(){
    this.patientService.getAllPatients().subscribe({
      next: (data) => {
        this.patients.set(data);
        this.filteredPatients.set(data);
    },
      error: () => console.log('Failed to load patients'),
    });
  }

  openDocuments(patientId: number){
    this.router.navigate(['/documents', patientId]);
  }

  onSearch(event: Event){
    const term = (event.target as HTMLInputElement).value.toLowerCase();
    this.searchTerm = term;
    this.filteredPatients.set(
      this.patients().filter(p => 
        p.fullName.toLowerCase().includes(term) ||
        p.phoneNumber.includes(term)
      )
    );
  }
}
