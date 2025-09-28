package com.example.backend;

import com.example.backend.configs.FileStorageProperty;
import jakarta.annotation.PostConstruct;
import org.modelmapper.ModelMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;

import java.io.File;
import java.util.TimeZone;

@SpringBootApplication
@EnableConfigurationProperties({FileStorageProperty.class})
@EnableAsync
public class BackendApplication {

    @PostConstruct
    public void init() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Bangkok"));
    }

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }



    @Bean(name = "customModelMapper")
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

}
