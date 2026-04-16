package com.mytree;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * MyTree Backend Application
 * 
 * QR + GPS + Photo + AI Verification দিয়ে গাছ লাগানোর verifiable record তৈরি
 * 
 * @author MyTree Team
 */
@SpringBootApplication
@EnableAsync
public class MyTreeApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyTreeApplication.class, args);
    }

}
