package com.hcl.notificationlab;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Bean;

@Configuration
@ComponentScan("com.hcl.notificationlab")
public class AppConfig {

    @Bean
    public NotificationFormatter notificationFormatter() {

        System.out.println(
                "[Configuration] NotificationFormatter bean created");

        return new NotificationFormatter();
    }
}