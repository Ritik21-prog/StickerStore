package com.eazybytes.eazystore;

import com.eazybytes.eazystore.dto.ContactInfoDto;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableCaching
@EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")
@EnableConfigurationProperties(value = {ContactInfoDto.class})
public class EazystoreApplication {

	public static void main(String[] args) {
        System.out.println(
                "SPRING_PROFILES_ACTIVE = " +
                        System.getenv("SPRING_PROFILES_ACTIVE"));
        SpringApplication.run(EazystoreApplication.class, args);
	}

}
