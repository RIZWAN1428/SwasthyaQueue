import { Component, computed, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Dashboard as DashboardService, DashboardResponse } from '../../services/dashboard';


@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard implements OnInit{

    dashboard = signal<DashboardResponse | null>(null); 

    constructor(private dashboardService: DashboardService) { }

    ngOnInit() {
      this.dashboardService.getDashboardSummary().subscribe({
        next: (data) => {
          this.dashboard.set(data);
        },
        error: (err) => {
          console.log('Failed to Load Dashboard', err);
        },
      });
    }

    // computed() — recalculates automatically when dashboard() signal changes. No manual refresh needed.
    deptChartData = computed(() =>  {
        const data = this.dashboard()?.tokensPerDepartment;
        if (!data) return [];
        const max = Math.max(...Object.values(data), 1);
    return Object.entries(data).map(([name, count]) => ({
      name,
      count,
      //percent is for the bar width in CSS  — Cardiology has the max (1), so it gets 100% width. ENT has 0, so 0% width.
      percent: (count / max) * 100
    }));
  });

  severityChartData = computed(() => {
  const data = this.dashboard()?.severityDistribution;
  if (!data) return [];
  //Math.max doesn't accept arrays, it accepts individual numbers: Math.max(1, 0, 0) not Math.max([1, 0, 0]).
  const max = Math.max(...Object.values(data), 1);
  return [1, 2, 3, 4, 5].map(level => ({
    level,
    count: data[level] || 0,
    percent: ((data[level] || 0) / max) * 100
  }));
});
}
