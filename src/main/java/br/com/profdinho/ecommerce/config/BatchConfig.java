package br.com.profdinho.ecommerce.config;

import br.com.profdinho.ecommerce.job.OrderItemProcessor;
import br.com.profdinho.ecommerce.job.OrderItemReader;
import br.com.profdinho.ecommerce.job.OrderItemWriter;
import br.com.profdinho.ecommerce.model.Order;
import lombok.AllArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@AllArgsConstructor
public class BatchConfig {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private OrderItemReader orderItemReader;

    @Autowired
    private OrderItemProcessor orderItemProcessor;

    @Autowired
    private OrderItemWriter orderItemWriter;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private static final int CHUNK_SIZE = 100;

    @Bean
    public Job processOrderJob(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new JobBuilder("processOrderJob", jobRepository)
                .start(orderProcessingStep(jobRepository, transactionManager))
                .build();
    }

    @Bean
    public Step orderProcessingStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("orderProcessingStep", jobRepository)
                .<Order, Order>chunk(CHUNK_SIZE, transactionManager)
                .reader(orderItemReader)
                .processor(orderItemProcessor)
                .writer(orderItemWriter)
                .faultTolerant()
                .skipLimit(10)
                .skip(Exception.class)
                .retryLimit(3)
                .retry(Exception.class)
                .build();
    }
}