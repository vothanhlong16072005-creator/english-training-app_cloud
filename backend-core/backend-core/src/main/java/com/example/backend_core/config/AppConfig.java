package com.example.backend_core.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableAsync
public class AppConfig {

    @Bean
    @Primary
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(15_000);
        factory.setReadTimeout(65_000);
        return new RestTemplate(factory);
    }

    /**
     * Short-timeout client exclusively for the self-hosted primary AI container
     * so sleeping/stalled nodes trigger Groq Cloud failover within 10s
     * well before Render's HTTP proxy timeout.
     */
    @Bean(name = "primaryAiRestTemplate")
    public RestTemplate primaryAiRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(4_000);
        factory.setReadTimeout(10_000);
        return new RestTemplate(factory);
    }

    @Bean(name = "cloudStudioExecutor")
    public TaskExecutor cloudStudioExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(20);
        executor.setThreadNamePrefix("cloud-studio-");
        executor.initialize();
        return executor;
    }
}