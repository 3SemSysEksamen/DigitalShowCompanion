package org.example.backend.utils.timeEstimation;

import org.example.backend.utils.timeEstimation.dto.ConstantDuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class DurationBeanProperties {
    private static final ConstantDuration DKK_DEFAULT = new ConstantDuration(Duration.ofMinutes(3));


    @Bean
    public ConstantDuration constantDuration(){
        return DKK_DEFAULT;
    }
}
