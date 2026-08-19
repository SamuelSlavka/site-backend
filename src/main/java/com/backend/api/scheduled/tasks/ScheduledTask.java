package com.backend.api.scheduled.tasks;

import com.backend.api.modules.scheduled.application.ScheduledApplicationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTask {
    private final ScheduledApplicationService scheduledApplicationService;

    public ScheduledTask(ScheduledApplicationService scheduledApplicationService) {
        this.scheduledApplicationService = scheduledApplicationService;
    }

    // Runs every 30 minutes
    @Scheduled(fixedRate = 1800000)
    public void performTask() {
        scheduledApplicationService.refreshFeeds();
    }
}
