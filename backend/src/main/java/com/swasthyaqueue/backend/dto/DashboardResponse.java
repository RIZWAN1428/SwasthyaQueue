package com.swasthyaqueue.backend.dto;
import  java.util.List;
import java.util.Map;

public class DashboardResponse {
    private int totalDepartments;
    private int totalPatientsWaiting;
    private List<String> departmentsWithAlerts;
    private Map<String, Integer> tokensPerDepartment;
    private Map<Integer, Integer> severityDistribution;

    public DashboardResponse(int totalDepartments, int totalPatientsWaiting, List<String> departmentsWithAlerts,Map<String, Integer> tokensPerDepartment,
                          Map<Integer, Integer> severityDistribution) {
        this.totalDepartments = totalDepartments;
        this.totalPatientsWaiting = totalPatientsWaiting;
        this.departmentsWithAlerts = departmentsWithAlerts;
        this.tokensPerDepartment = tokensPerDepartment;
        this.severityDistribution = severityDistribution;

    }

    public int getTotalDepartments() { return totalDepartments; }
    public int getTotalPatientsWaiting() { return totalPatientsWaiting; }
    public List<String> getDepartmentsWithAlerts() { return departmentsWithAlerts; }
    public Map<String, Integer> getTokensPerDepartment() { return tokensPerDepartment; }
    public Map<Integer, Integer> getSeverityDistribution() { return severityDistribution; }
}
