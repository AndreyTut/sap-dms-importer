package com.example.sapdms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class SapDmsImporterApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(SapDmsImporterApplication.class);

        boolean serve = args.length > 0 && args[0].equals("serve");

        if (serve) {
            application.setWebApplicationType(WebApplicationType.SERVLET);
        } else {
            application.setWebApplicationType(WebApplicationType.NONE);
        }

        ConfigurableApplicationContext context = application.run(args);

        if (!serve) {
            context.close();
        }
    }

}
