package org.springai.videomonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class VideoMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(VideoMonitorApplication.class, args);
    }

}
