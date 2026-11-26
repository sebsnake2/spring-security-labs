package com.example.scheduler.scheduling;

import net.javacrumbs.shedlock.core.LockAssert;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LockedMaintenanceJob {

    private static final Logger log =
            LoggerFactory.getLogger(LockedMaintenanceJob.class);

    private final JdbcTemplate jdbcTemplate;
    private final String instanceId;

    public LockedMaintenanceJob(
            JdbcTemplate jdbcTemplate,
            @Value("${INSTANCE_ID:local}") String instanceId
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.instanceId = instanceId;
    }

    @Scheduled(cron = "${lab10.scheduled.cron}")
    @SchedulerLock(
            name = "lab10ProcessedEventsJob",
            lockAtMostFor = "9s",
            lockAtLeastFor = "9s"
    )
    public void run() {
        LockAssert.assertLocked();

        Long processedEvents = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM processed_task_events",
                Long.class
        );

        log.info(
                "LAB10 SHEDLOCK JOB EXECUTED: instance={}, processedEvents={}",
                instanceId,
                processedEvents
        );
    }
}