package com.rq.satellite.module.bq.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "geoserver")
public class GeoServerConfig {
    private String url;
    private String username;
    private String password;
    private String workspace;
    private String uploadDir;
}
