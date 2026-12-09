package com.swasthyaqueue.backend.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.swasthyaqueue.backend.dto.DashboardResponse;
import com.swasthyaqueue.backend.entity.Department;
import com.swasthyaqueue.backend.entity.QueueToken;
import com.swasthyaqueue.backend.entity.TokenStatus;
import com.swasthyaqueue.backend.repository.DepartmentRepository;
import com.swasthyaqueue.backend.repository.QueueTokenRepository;
import com.swasthyaqueue.backend.security.CurrentUser;

@Service 
public class DashboardService {

    @Autowired
    private QueueTokenService queueTokenService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private QueueTokenRepository queueTokenRepository;

    public DashboardResponse getDashboardSummary(){
        List<Department> allDepartments = departmentRepository.findByHospitalId(CurrentUser.getHospitalId());
        int totalDepartments = allDepartments.size();

        int totalPatientsWaiting = 0;
        List<String> departmentsWithAlerts = new ArrayList<>();
        Map<String, Integer> tokensPerDepartment = new HashMap<>();
        Map<Integer, Integer> severityDistribution = new HashMap<>();
        for (Department department : allDepartments) {
        List<QueueToken> waitingTokens = queueTokenRepository.findByDepartmentAndStatus(department, TokenStatus.WAITING);
        totalPatientsWaiting += waitingTokens.size();

        queueTokenService.calculateWaitTimesAndAlerts(waitingTokens, department);

        boolean hasAlert = waitingTokens.stream().anyMatch(token -> token.getShouldAlert());

        if (hasAlert) {
            departmentsWithAlerts.add(department.getName());
        }
        tokensPerDepartment.put(department.getName(), waitingTokens.size());
        for (QueueToken token : waitingTokens) {
            int severity = token.getSeverityScore();
            severityDistribution.put(severity, severityDistribution.getOrDefault(severity, 0) + 1);
        }
        
    }
    return new DashboardResponse(totalDepartments, totalPatientsWaiting, departmentsWithAlerts, tokensPerDepartment, severityDistribution);

    }
} 