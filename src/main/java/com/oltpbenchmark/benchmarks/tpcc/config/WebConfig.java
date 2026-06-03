package com.oltpbenchmark.benchmarks.tpcc.config;

import com.oltpbenchmark.benchmarks.tpcc.interceptors.MasterProfiledInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final MasterProfiledInterceptor masterInterceptor;

    public WebConfig(MasterProfiledInterceptor masterInterceptor) {
        this.masterInterceptor = masterInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(masterInterceptor).addPathPatterns("/api/**", "/tpcc/**");
    }
}
