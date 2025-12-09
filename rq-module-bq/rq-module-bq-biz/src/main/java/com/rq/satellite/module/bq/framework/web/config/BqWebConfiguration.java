package com.rq.satellite.module.bq.framework.web.config;

import com.rq.satellite.framework.swagger.config.RqSwaggerAutoConfiguration;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * bq 模块的 web 组件的 Configuration
 *
 * @author 睿淇科技
 */
@Configuration(proxyBeanMethods = false)
public class BqWebConfiguration {

    /**
     * bq 模块的 API 分组
     */
    @Bean
    public GroupedOpenApi bqGroupedOpenApi() {
        return RqSwaggerAutoConfiguration.buildGroupedOpenApi("bq");
    }

}
