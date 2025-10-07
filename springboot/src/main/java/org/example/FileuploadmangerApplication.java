package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
//        (exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
public class FileuploadmangerApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(FileuploadmangerApplication.class, args);
    }
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(FileuploadmangerApplication.class);
    }

}