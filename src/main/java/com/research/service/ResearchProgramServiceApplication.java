package com.research.service;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ResearchProgramServiceApplication {
    
    public static void main(String[] args) {
    	// Force correct timezone for JVM
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        System.out.println("JVM DEFAULT TIMEZONE = " + TimeZone.getDefault().getID());
        System.out.println("Scanning Base Package: " + ResearchProgramServiceApplication.class.getPackageName());


        SpringApplication.run(ResearchProgramServiceApplication.class, args);
    }
}



