package com.eventsphere.identity.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SupabaseAdminProperties.class)
public class IdentitySupabaseConfiguration {}
