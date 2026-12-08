import { Component, OnInit, signal } from '@angular/core';
import { Department, DepartmentResponse } from '../../services/department';
import { FormControl, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { QueueToken } from '../../services/queue-token';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-create-token',
  imports: [ReactiveFormsModule, RouterLink, FormsModule],
  templateUrl: './create-token.html',
  styleUrl: './create-token.scss',
})
export class CreateToken implements OnInit {

  departments = signal<DepartmentResponse[]>([]);
  //! tells TypeScript "trust me, this will definitely be set before it's used
  patiendId!: number;
  errorMessage = '';
  symptoms = '';
  triaging = signal(false);
  triageReason = signal('');

  tokenForm = new FormGroup({
    departmentId: new FormControl('', Validators.required),
    severityScore: new FormControl('', Validators.required),
  });

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private queueTokenService: QueueToken,
    private departmentService: Department
  ) {}

  ngOnInit() {
    this.patiendId = Number(this.route.snapshot.paramMap.get('patientId'));

    this.departmentService.getAllDepartments().subscribe({
      next: (data) => this.departments.set(data),

      error: () => console.log('Failed to load deprtments'),
    });
  }

  OnSubmit(){
    const departmentId = Number(this.tokenForm.value.departmentId);
    const severityScore = Number(this.tokenForm.value.severityScore);

    this.queueTokenService.createToken(this.patiendId, departmentId,  severityScore).subscribe({
      next: (response) =>  {
        this.router.navigate(['/queue', departmentId]);
      },
      error: (err) =>{
        //err.error?.error-backend's error responses look like {"error": "message"}; this pulls that exact message out  falling back to a generic message if it's missing.
        this.errorMessage = err.error?.error || 'Failed to create token.';
      },
    })
  }
/*
  staff types symptoms → we send department names to LLM → LLM returns a name like "Neurology"
  " → we find that department's ID from our list → patchValue fills the form dropdowns automatically.
 */
  suggest(){
    if (!this.symptoms.trim()) return;
    this.triaging.set(true);
    this.triageReason.set('');

    const deptNames = this.departments().map(d => d.name);

    this.queueTokenService.triage(this.symptoms, deptNames).subscribe({
      next : (result) =>{
        this.triaging.set(false);
        this.triageReason.set(result.reason);

        // Find the department ID that matches the LLM's suggestion

        const match = this.departments().find(d => d.name === result.department);
        if(match){
          this.tokenForm.patchValue({ departmentId: String(match.id) });
        }
        this.tokenForm.patchValue({ severityScore: String(result.severity) })

      },
      error: () => {
        this.triaging.set(false);
        this.triageReason.set('Could not get suggestion. Choose manually.');
      },
    });
  }
}
