import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';


export interface DashboardResponse {
  totalDepartments: number;
  totalPatientsWaiting: number;
  departmentsWithAlerts: string[];
  tokensPerDepartment: { [key: string]: number };
  severityDistribution: { [key: string]: number };
}

@Injectable({
  providedIn: 'root',
})
export class Dashboard {

  private apiUrl = '${environment.apiUrl}/api/dashboard';

  constructor(private http: HttpClient) {}

  getDashboardSummary() {
    return this.http.get<DashboardResponse>(this.apiUrl);
  }
}