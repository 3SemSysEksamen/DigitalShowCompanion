package org.example.backend.utils.timeEstimation;

import org.example.backend.utils.timeEstimation.dto.ConstantDuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class DurationBeanProperties {


    @Bean
    public DogDurationPolicy constantDuration(){
        return ConstantDuration.DKK_DEFAULT;
    }
}
