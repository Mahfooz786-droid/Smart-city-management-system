package com.smartcity.concurrency;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class ComplaintProcessingConcurrencyTest {

    @BeforeEach
    void resetCounter() {
        ComplaintProcessing.resetCount();
    }

    @Test
    void manyConcurrentTasks_incrementCounterExactlyOnceEach() throws InterruptedException {
        int totalTasks = 100;
        List<ComplaintProcessing> tasks = new ArrayList<>(totalTasks);
        for (int i = 1; i <= totalTasks; i++) {
            tasks.add(new ComplaintProcessing("Complaint #" + i));
        }

        try (ComplaintProcessingExecutor exec = new ComplaintProcessingExecutor(8)) {
            boolean done = exec.processAll(tasks, 15, TimeUnit.SECONDS);
            assertThat(done).isTrue();
        }
        assertThat(ComplaintProcessing.getComplaintCount()).isEqualTo(totalTasks);
    }

    @Test
    void evenWithMultipleInstances_noLostIncrements() throws InterruptedException {
        int instances = 50;
        List<ComplaintProcessing> tasks = new ArrayList<>(instances);
        for (int i = 0; i < instances; i++) {
            tasks.add(new ComplaintProcessing("Instance-" + i));
        }

        try (ComplaintProcessingExecutor exec = new ComplaintProcessingExecutor(10)) {
            boolean done = exec.processAll(tasks, 10, TimeUnit.SECONDS);
            assertThat(done).isTrue();
        }
        assertThat(ComplaintProcessing.getComplaintCount()).isEqualTo(instances);
    }
}
