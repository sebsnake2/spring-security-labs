package com.example.scheduler.scheduling;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LockedMaintenanceJobTest {

    @Test
    void scheduledJobIsProtectedByShedLock() throws Exception {
        Method method = LockedMaintenanceJob.class.getDeclaredMethod("run");

        Scheduled scheduled = method.getAnnotation(Scheduled.class);
        SchedulerLock schedulerLock = method.getAnnotation(SchedulerLock.class);

        assertNotNull(scheduled);
        assertNotNull(schedulerLock);

        assertEquals("${lab10.scheduled.cron}", scheduled.cron());
        assertEquals("lab10ProcessedEventsJob", schedulerLock.name());
        assertEquals("9s", schedulerLock.lockAtMostFor());
        assertEquals("9s", schedulerLock.lockAtLeastFor());
    }
}