package com.campus.grievance.service;

import com.campus.grievance.dto.FacultyCreateRequest;
import com.campus.grievance.dto.FacultyDto;
import com.campus.grievance.dto.FacultyUpdateRequest;
import com.campus.grievance.entity.Department;
import com.campus.grievance.entity.Faculty;
import com.campus.grievance.entity.User;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.repository.DepartmentRepository;
import com.campus.grievance.repository.FacultyRepository;
import com.campus.grievance.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FacultyService {

    private static final Logger log = LoggerFactory.getLogger(FacultyService.class);

    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public FacultyService(FacultyRepository facultyRepository,
                          DepartmentRepository departmentRepository,
                          UserRepository userRepository) {
        this.facultyRepository = facultyRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<FacultyDto> getAllFaculty() {
        return getAllFaculty(null, null, null, null);
    }

    @Transactional(readOnly = true)
    public List<FacultyDto> getAllFaculty(String category, Long departmentId, Boolean isActive, String search) {
        List<Faculty> list = facultyRepository.findAll();

        return list.stream()
                .filter(f -> {
                    if (category != null && !category.trim().isEmpty() && !"ALL".equalsIgnoreCase(category)) {
                        if (f.getCategory() == null || !f.getCategory().equalsIgnoreCase(category.trim())) {
                            return false;
                        }
                    }
                    if (departmentId != null) {
                        if (f.getDepartment() == null || !departmentId.equals(f.getDepartment().getId())) {
                            return false;
                        }
                    }
                    if (isActive != null) {
                        if (!isActive.equals(f.getIsActive())) {
                            return false;
                        }
                    }
                    if (search != null && !search.trim().isEmpty()) {
                        String q = search.toLowerCase().trim();
                        boolean nameMatch = f.getFullName() != null && f.getFullName().toLowerCase().contains(q);
                        boolean idMatch = f.getFacultyId() != null && f.getFacultyId().toLowerCase().contains(q);
                        boolean emailMatch = f.getEmail() != null && f.getEmail().toLowerCase().contains(q);
                        boolean phoneMatch = f.getPhone() != null && f.getPhone().toLowerCase().contains(q);
                        boolean desigMatch = f.getDesignation() != null && f.getDesignation().toLowerCase().contains(q);
                        if (!nameMatch && !idMatch && !emailMatch && !phoneMatch && !desigMatch) {
                            return false;
                        }
                    }
                    return true;
                })
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FacultyDto> getActiveFaculty(Long departmentId) {
        return getActiveFaculty(null, departmentId);
    }

    @Transactional(readOnly = true)
    public List<FacultyDto> getActiveFaculty(String category, Long departmentId) {
        List<Faculty> list;
        if (category != null && !category.trim().isEmpty() && !"ALL".equalsIgnoreCase(category)) {
            if (departmentId != null) {
                list = facultyRepository.findByIsActiveTrueAndCategoryAndDepartmentId(category.trim(), departmentId);
            } else {
                list = facultyRepository.findByIsActiveTrueAndCategory(category.trim());
            }
        } else if (departmentId != null) {
            list = facultyRepository.findByIsActiveTrueAndDepartmentId(departmentId);
        } else {
            list = facultyRepository.findByIsActiveTrue();
        }

        return list.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FacultyDto getFacultyById(Long id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty/Staff", "id", id));
        return mapToDto(faculty);
    }

    @Transactional
    public synchronized String generateNextFacultyId(String category, Long departmentId) {
        String categoryPrefix = getCategoryPrefix(category);
        String departmentCode = getDepartmentCode(departmentId);
        String prefix = categoryPrefix + "-" + departmentCode + "-";

        int maxSeq = 0;
        List<Faculty> allFaculty = facultyRepository.findAll();
        for (Faculty f : allFaculty) {
            if (f.getFacultyId() != null && f.getFacultyId().toUpperCase().startsWith(prefix.toUpperCase())) {
                String suffix = f.getFacultyId().substring(prefix.length());
                try {
                    int seq = Integer.parseInt(suffix.trim());
                    if (seq > maxSeq) {
                        maxSeq = seq;
                    }
                } catch (NumberFormatException ignored) {
                    // Non-numeric suffix in legacy format, ignore for sequence calculation
                }
            }
        }

        int nextSeq = maxSeq + 1;
        String generatedId = String.format("%s%03d", prefix, nextSeq);

        while (facultyRepository.existsByFacultyId(generatedId)) {
            nextSeq++;
            generatedId = String.format("%s%03d", prefix, nextSeq);
        }

        return generatedId;
    }

    private String getCategoryPrefix(String category) {
        if (category == null || category.trim().isEmpty()) {
            return "STF";
        }
        String catUpper = category.trim().toUpperCase();
        if (catUpper.contains("ACADEMIC") || catUpper.contains("FACULTY")) {
            return "FAC";
        } else if (catUpper.contains("HOSTEL")) {
            return "HST";
        } else if (catUpper.contains("MESS") || catUpper.contains("DINING") || catUpper.contains("CATERING")) {
            return "MSS";
        } else if (catUpper.contains("INFRASTRUCTURE") || catUpper.contains("INFRA") || catUpper.contains("MAINTENANCE")) {
            return "INF";
        } else if (catUpper.contains("ADMINISTRATION") || catUpper.contains("ADMIN")) {
            return "ADM";
        } else {
            return "OTH";
        }
    }

    private String getDepartmentCode(Long departmentId) {
        if (departmentId == null) {
            return "GEN";
        }
        Department department = departmentRepository.findById(departmentId).orElse(null);
        if (department == null || department.getName() == null || department.getName().trim().isEmpty()) {
            return "GEN";
        }

        String deptNameUpper = department.getName().trim().toUpperCase();

        if (deptNameUpper.contains("ACADEMIC") || deptNameUpper.contains("COMPUTER")) {
            return "CS";
        } else if (deptNameUpper.contains("HOSTEL")) {
            return "BH";
        } else if (deptNameUpper.contains("MESS") || deptNameUpper.contains("DINING") || deptNameUpper.contains("CATERING")) {
            return "MS";
        } else if (deptNameUpper.contains("INFRASTRUCTURE") || deptNameUpper.contains("MAINTENANCE")) {
            return "IF";
        } else if (deptNameUpper.contains("ELECTRICAL")) {
            return "EE";
        } else if (deptNameUpper.contains("MECHANICAL")) {
            return "ME";
        } else if (deptNameUpper.contains("CIVIL")) {
            return "CE";
        } else if (deptNameUpper.contains("ADMINISTRATION") || deptNameUpper.contains("ADMINISTRATIVE")) {
            return "ADM";
        } else if (deptNameUpper.contains("SUPPORT")) {
            return "SUP";
        } else {
            String cleaned = deptNameUpper.replaceAll("(?i)\\b(DEPARTMENT|DEPT|OF|AND|THE)\\b", "").trim();
            String[] words = cleaned.split("\\s+");
            StringBuilder codeBuilder = new StringBuilder();
            for (String word : words) {
                if (!word.isEmpty()) {
                    codeBuilder.append(word.charAt(0));
                }
            }
            String code = codeBuilder.toString().replaceAll("[^A-Z0-9]", "");
            if (code.length() >= 2) {
                return code.substring(0, Math.min(code.length(), 3));
            } else if (deptNameUpper.replaceAll("[^A-Z0-9]", "").length() >= 2) {
                return deptNameUpper.replaceAll("[^A-Z0-9]", "").substring(0, 2);
            } else {
                return "DP";
            }
        }
    }

    @Transactional
    public FacultyDto createFaculty(FacultyCreateRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        if (facultyRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessRuleViolationException("Email '" + normalizedEmail + "' is already registered");
        }

        if (request.getDesignation() == null || request.getDesignation().trim().isEmpty()) {
            throw new BusinessRuleViolationException("Designation/Role is required and cannot be blank");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        String category = request.getCategory() != null && !request.getCategory().trim().isEmpty()
                ? request.getCategory().trim()
                : "Academic / Faculty";

        // Auto-generate / validate previewed or manually edited Staff / Faculty ID
        String expectedId = generateNextFacultyId(category, department.getId());
        String facultyIdToUse;

        if (request.getFacultyId() != null) {
            String clientProvidedId = request.getFacultyId().trim();

            if (clientProvidedId.isEmpty()) {
                throw new BusinessRuleViolationException("Staff / Faculty ID cannot be empty");
            }

            if (clientProvidedId.length() < 2 || clientProvidedId.length() > 50) {
                throw new BusinessRuleViolationException("Staff / Faculty ID must be between 2 and 50 characters");
            }

            if (facultyRepository.existsByFacultyId(clientProvidedId)) {
                String deptCode = getDepartmentCode(department.getId());
                String catPrefix = getCategoryPrefix(category);
                String expectedPrefix = catPrefix + "-" + deptCode;

                if (clientProvidedId.toUpperCase().startsWith(expectedPrefix.toUpperCase())) {
                    throw new BusinessRuleViolationException("The previewed Staff / Faculty ID '" + clientProvidedId + "' is stale or no longer available. Current next ID is '" + expectedId + "'. Please refresh to update.");
                } else {
                    throw new BusinessRuleViolationException("Staff / Faculty ID '" + clientProvidedId + "' is already in use by another record");
                }
            }

            facultyIdToUse = clientProvidedId;
        } else {
            facultyIdToUse = expectedId;
        }

        Faculty faculty = Faculty.builder()
                .facultyId(facultyIdToUse)
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .category(category)
                .phone(request.getPhone() != null ? request.getPhone().trim() : null)
                .department(department)
                .designation(request.getDesignation().trim())
                .assignedArea(request.getAssignedArea() != null ? request.getAssignedArea().trim() : null)
                .specialization(request.getSpecialization() != null ? request.getSpecialization().trim() : null)
                .shift(request.getShift() != null ? request.getShift().trim() : null)
                .workType(request.getWorkType() != null ? request.getWorkType().trim() : null)
                .officeSection(request.getOfficeSection() != null ? request.getOfficeSection().trim() : null)
                .additionalNotes(request.getAdditionalNotes() != null ? request.getAdditionalNotes().trim() : null)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        Faculty savedFaculty = facultyRepository.save(faculty);
        return mapToDto(savedFaculty);
    }

    @Transactional
    public FacultyDto updateFaculty(Long id, FacultyUpdateRequest request) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty/Staff", "id", id));

        String normalizedEmail = request.getEmail().toLowerCase().trim();

        if (facultyRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            throw new BusinessRuleViolationException("Email '" + normalizedEmail + "' is already in use by another record");
        }

        if (request.getDesignation() == null || request.getDesignation().trim().isEmpty()) {
            throw new BusinessRuleViolationException("Designation/Role is required and cannot be blank");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));

        String category = request.getCategory() != null && !request.getCategory().trim().isEmpty()
                ? request.getCategory().trim()
                : faculty.getCategory();

        // Preserve existing faculty ID - never regenerate on edit
        String facultyIdToKeep = (request.getFacultyId() != null && !request.getFacultyId().trim().isEmpty())
                ? request.getFacultyId().trim()
                : faculty.getFacultyId();

        if (!facultyIdToKeep.equalsIgnoreCase(faculty.getFacultyId())) {
            if (facultyRepository.existsByFacultyIdAndIdNot(facultyIdToKeep, id)) {
                throw new BusinessRuleViolationException("Staff/Faculty ID '" + facultyIdToKeep + "' is already in use by another record");
            }
        }

        faculty.setFacultyId(facultyIdToKeep);
        faculty.setFullName(request.getFullName().trim());
        faculty.setEmail(normalizedEmail);
        faculty.setCategory(category);
        faculty.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        faculty.setDepartment(department);
        faculty.setDesignation(request.getDesignation().trim());
        faculty.setAssignedArea(request.getAssignedArea() != null ? request.getAssignedArea().trim() : null);
        faculty.setSpecialization(request.getSpecialization() != null ? request.getSpecialization().trim() : null);
        faculty.setShift(request.getShift() != null ? request.getShift().trim() : null);
        faculty.setWorkType(request.getWorkType() != null ? request.getWorkType().trim() : null);
        faculty.setOfficeSection(request.getOfficeSection() != null ? request.getOfficeSection().trim() : null);
        faculty.setAdditionalNotes(request.getAdditionalNotes() != null ? request.getAdditionalNotes().trim() : null);
        faculty.setIsActive(request.getIsActive());

        Faculty updatedFaculty = facultyRepository.save(faculty);
        return mapToDto(updatedFaculty);
    }

    @Transactional
    public FacultyDto toggleFacultyStatus(Long id, Boolean isActive) {
        if (isActive == null) {
            throw new BusinessRuleViolationException("Status (isActive) must be provided");
        }

        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty/Staff", "id", id));

        faculty.setIsActive(isActive);
        Faculty updatedFaculty = facultyRepository.save(faculty);

        if (faculty.getEmail() != null && !faculty.getEmail().trim().isEmpty()) {
            String normalizedEmail = faculty.getEmail().toLowerCase().trim();
            List<User> matchingUsers = userRepository.findAllByEmailIgnoreCase(normalizedEmail);

            if (matchingUsers.size() == 1) {
                User user = matchingUsers.get(0);
                user.setIsActive(isActive);
                userRepository.save(user);
                log.info("Synchronized user account status (isActive={}) for email: {}", isActive, normalizedEmail);
            } else if (matchingUsers.size() > 1) {
                log.warn("Ambiguous User mapping: found {} user accounts with email '{}'. Skipping User account status synchronization.",
                        matchingUsers.size(), normalizedEmail);
            } else {
                log.info("No corresponding User account found for faculty email '{}'. Directory status updated.", normalizedEmail);
            }
        }

        return mapToDto(updatedFaculty);
    }

    public FacultyDto mapToDto(Faculty faculty) {
        return FacultyDto.builder()
                .id(faculty.getId())
                .facultyId(faculty.getFacultyId())
                .fullName(faculty.getFullName())
                .email(faculty.getEmail())
                .category(faculty.getCategory())
                .phone(faculty.getPhone())
                .departmentId(faculty.getDepartment() != null ? faculty.getDepartment().getId() : null)
                .departmentName(faculty.getDepartment() != null ? faculty.getDepartment().getName() : null)
                .designation(faculty.getDesignation())
                .assignedArea(faculty.getAssignedArea())
                .specialization(faculty.getSpecialization())
                .shift(faculty.getShift())
                .workType(faculty.getWorkType())
                .officeSection(faculty.getOfficeSection())
                .additionalNotes(faculty.getAdditionalNotes())
                .isActive(faculty.getIsActive())
                .createdAt(faculty.getCreatedAt())
                .build();
    }
}
