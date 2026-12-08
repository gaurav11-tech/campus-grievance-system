package com.campus.grievance.scheduler;

import com.campus.grievance.entity.Complaint;
import com.campus.grievance.entity.Role;
import com.campus.grievance.entity.Status;
import com.campus.grievance.entity.StatusHistory;
import com.campus.grievance.entity.User;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.StatusHistoryRepository;
import com.campus.grievance.repository.UserRepository;
import com.campus.grievance.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class SLAEscalationScheduler {

    private static final Logger log = LoggerFactory.getLogger(SLAEscalationScheduler.class);

    private final ComplaintRepository complaintRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Value("${app.sla.default-days:5}")
    private int defaultSlaDays;

    public SLAEscalationScheduler(ComplaintRepository complaintRepository,
                                  StatusHistoryRepository statusHistoryRepository,
                                  UserRepository userRepository,
                                  NotificationService notificationService) {
        this.complaintRepository = complaintRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Scheduled(cron = "0 0 1 * * ?") // Daily at 01:00 AM
    @Transactional
    public int runSlaEscalationCheck() {
        log.info("Starting SLA Escalation Background Job (Default SLA: {} days)...", defaultSlaDays);

        // Strictly target IN_PROGRESS or REOPENED non-escalated complaints
        List<Complaint> inProgressList = complaintRepository.findByStatus(Status.IN_PROGRESS);
        List<Complaint> reopenedList = complaintRepository.findByStatus(Status.REOPENED);

        List<Complaint> activeComplaints = new java.util.ArrayList<>();
        if (inProgressList != null) activeComplaints.addAll(inProgressList);
        if (reopenedList != null) activeComplaints.addAll(reopenedList);

        activeComplaints = activeComplaints.stream()
                .filter(c -> !Boolean.TRUE.equals(c.getIsEscalated()))
                .collect(Collectors.toList());

        List<User> adminUsers = userRepository.findByRole(Role.ADMIN);
        int escalatedCount = 0;

        for (Complaint complaint : activeComplaints) {
            int allowedSlaDays = (complaint.getCategory() != null && complaint.getCategory().getDefaultSlaDays() != null)
                    ? complaint.getCategory().getDefaultSlaDays()
                    : defaultSlaDays;

            // SLA calculation basis MUST be from active status entry in the CURRENT cycle
            Optional<StatusHistory> activeHistory = Optional.empty();
            if (complaint.getCycleNumber() != null) {
                activeHistory = statusHistoryRepository
                        .findFirstByComplaintIdAndNewStatusAndCycleNumberOrderByCreatedAtDesc(
                                complaint.getId(), complaint.getStatus(), complaint.getCycleNumber());
                if (activeHistory.isEmpty() && complaint.getStatus() == Status.REOPENED) {
                    activeHistory = statusHistoryRepository
                            .findFirstByComplaintIdAndNewStatusAndCycleNumberOrderByCreatedAtDesc(
                                    complaint.getId(), Status.IN_PROGRESS, complaint.getCycleNumber());
                }
            }

            if (activeHistory.isEmpty()) {
                activeHistory = statusHistoryRepository
                        .findFirstByComplaintIdAndNewStatusOrderByCreatedAtDesc(complaint.getId(), complaint.getStatus());
            }

            if (activeHistory.isEmpty()) {
                activeHistory = statusHistoryRepository
                        .findFirstByComplaintIdAndNewStatusOrderByCreatedAtDesc(complaint.getId(), Status.IN_PROGRESS);
            }

            LocalDateTime inProgressStart = activeHistory
                    .map(StatusHistory::getCreatedAt)
                    .orElseGet(() -> complaint.getUpdatedAt() != null ? complaint.getUpdatedAt() : complaint.getCreatedAt());

            long daysElapsed = ChronoUnit.DAYS.between(inProgressStart, LocalDateTime.now());

            if (daysElapsed >= allowedSlaDays) {
                Status previousStatus = complaint.getStatus(); // IN_PROGRESS
                complaint.setStatus(Status.ESCALATED);
                complaint.setIsEscalated(true);
                complaint.setEscalatedAt(LocalDateTime.now());

                complaintRepository.save(complaint);

                User systemUser = adminUsers.isEmpty() ? complaint.getStudent() : adminUsers.get(0);
                StatusHistory history = StatusHistory.builder()
                        .complaint(complaint)
                        .previousStatus(previousStatus)
                        .newStatus(Status.ESCALATED)
                        .changedByUser(systemUser)
                        .remarks("Auto-escalated by SLA Scheduler: In-Progress for " + daysElapsed + " days (SLA: " + allowedSlaDays + " days)")
                        .build();
                statusHistoryRepository.save(history);

                // Notify all Admin users of SLA escalation breach
                for (User admin : adminUsers) {
                    notificationService.createNotification(
                            admin,
                            "SLA Escalation Alert",
                            "Complaint ticket " + complaint.getTicketNumber() + " (" + complaint.getTitle() + ") in "
                                    + complaint.getDepartment().getName() + " has been IN_PROGRESS for " + daysElapsed + " days, exceeding SLA threshold (" + allowedSlaDays + " days) and is now ESCALATED.",
                            complaint.getId()
                    );
                }

                escalatedCount++;
                log.info("Escalated complaint ticket {} (ID: {}, IN_PROGRESS start: {})", complaint.getTicketNumber(), complaint.getId(), inProgressStart);
            }
        }

        log.info("SLA Escalation Background Job completed. Total complaints escalated: {}", escalatedCount);
        return escalatedCount;
    }
}
