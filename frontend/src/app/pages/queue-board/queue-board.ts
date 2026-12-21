import { Component, inject, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';

interface Department {
  id: number;
  name: string;
}

interface QueueToken {
  tokenNumber: string;
  departmentName: string;
  severityScore: number;
  status: string;
  estimatedWaitMinutes: number;
}

@Component({
  selector: 'app-queue-board',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './queue-board.html',
  styleUrl: './queue-board.scss'
})
export class QueueBoard implements OnInit, OnDestroy {
  private http = inject(HttpClient);
  private cdr = inject(ChangeDetectorRef);

  departments: Department[] = [];
  tokensByDept: { [key: number]: QueueToken[] } = {};
  private refreshInterval: any;

  ngOnInit() {
    this.loadData();
    this.refreshInterval = setInterval(() => this.loadData(), 15000);
  }

  ngOnDestroy() {
    clearInterval(this.refreshInterval);
  }

  loadData() {
    this.http.get<Department[]>('http://localhost:8080/api/departments').subscribe({
      next: (depts) => {
        this.departments = [...depts];
        this.cdr.detectChanges();
        depts.forEach(d => {
          this.http.get<QueueToken[]>(`http://localhost:8080/api/queue-tokens/department/${d.id}`).subscribe({
            next: (tokens) => {
              this.tokensByDept = { ...this.tokensByDept, [d.id]: tokens.filter(t => t.status === 'WAITING') };
              this.cdr.detectChanges();
            }
          });
        });
      }
    });
  }

  getTokens(deptId: number): QueueToken[] {
    return this.tokensByDept[deptId] || [];
  }

  getSeverityLabel(score: number): string {
    if (score >= 4) return 'CRITICAL';
    if (score >= 3) return 'URGENT';
    if (score >= 2) return 'MODERATE';
    return 'LOW';
  }
}