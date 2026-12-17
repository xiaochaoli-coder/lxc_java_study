package com.example.demo.module.user.profile;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProfileUrlCheckerConfiguration {

    @Bean
    @ConditionalOnMissingBean(ProfileUrlChecker.class)
    public ProfileUrlChecker profileUrlChecker() {
        return new DefaultProfileUrlChecker();
    }
}
