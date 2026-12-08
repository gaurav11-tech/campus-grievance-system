package com.campus.grievance.service;

import com.campus.grievance.entity.ComplaintCategory;
import com.campus.grievance.entity.Department;
import com.campus.grievance.exception.BusinessRuleViolationException;
import org.springframework.stereotype.Service;

@Service
public class ComplaintRoutingService {

    public Department determineTargetDepartment(ComplaintCategory category) {
        if (category == null) {
            throw new BusinessRuleViolationException("Invalid category specified for complaint routing");
        }

        Department defaultDepartment = category.getDefaultDepartment();
        if (defaultDepartment == null) {
            throw new BusinessRuleViolationException(
                    "Complaint category '" + category.getName() + "' has no assigned responsible department"
            );
        }

        return defaultDepartment;
    }
}
