package com.campus.grievance.config;

import com.campus.grievance.entity.Department;
import com.campus.grievance.repository.DepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Initializes default departments on startup if not already present in the database.
 * Ensures 'Other / General Support' exists for Other Staff registration without manual DB intervention.
 */
@Component
public class DepartmentDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DepartmentDataInitializer.class);

    public static final String OTHER_SUPPORT_DEPT_NAME = "Other / General Support";
    public static final String OTHER_SUPPORT_DESCRIPTION = "Provides campus auxiliary support, security, transport, maintenance, and general student/staff services";
    public static final String OTHER_SUPPORT_EMAIL = "support@campus.edu";

    private final DepartmentRepository departmentRepository;

    public DepartmentDataInitializer(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!departmentRepository.existsByName(OTHER_SUPPORT_DEPT_NAME)) {
            Department otherSupport = Department.builder()
                    .name(OTHER_SUPPORT_DEPT_NAME)
                    .description(OTHER_SUPPORT_DESCRIPTION)
                    .contactEmail(OTHER_SUPPORT_EMAIL)
                    .build();
            departmentRepository.save(otherSupport);
            log.info("Initialized default department: {}", OTHER_SUPPORT_DEPT_NAME);
        }
    }
}
