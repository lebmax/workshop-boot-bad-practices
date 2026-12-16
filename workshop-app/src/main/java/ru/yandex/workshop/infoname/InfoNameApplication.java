package ru.yandex.workshop.infoname;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@SpringBootConfiguration
@EnableAsync
public class InfoNameApplication {

    public static void main(String[] args) {
        SpringApplication.run(InfoNameApplication.class);
    }

}
