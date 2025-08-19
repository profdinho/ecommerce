package br.com.profdinho.ecommerce.job;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class JobScheduler {

    private final JobLauncher jobLauncher;

    private final Job processOrderJob;

    @Autowired
    public JobScheduler(JobLauncher jobLauncher, Job processOrderJob) {
        this.jobLauncher = jobLauncher;
        this.processOrderJob = processOrderJob;
    }

    @Scheduled(fixedRate = 2 * 60 * 1000)
    public void runOrderProcessingJob() throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("startAt", System.currentTimeMillis())
                .toJobParameters();

        jobLauncher.run(processOrderJob, jobParameters);
    }
}
