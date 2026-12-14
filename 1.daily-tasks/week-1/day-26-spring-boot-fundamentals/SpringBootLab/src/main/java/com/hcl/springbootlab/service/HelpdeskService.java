package com.hcl.springbootlab.service;

import com.hcl.springbootlab.config.HelpdeskProperties;
import org.springframework.stereotype.Service;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class HelpdeskService {

    private final HelpdeskProperties properties;

    public HelpdeskService(HelpdeskProperties properties) {
        this.properties = properties;
    }

    public Map<String, Object> getConfiguration() {

        Map<String, Object> config = new LinkedHashMap<>();

        config.put("appName", properties.getAppName());
        config.put("maxTickets", properties.getMaxTickets());
        config.put("notificationsEnabled",
                properties.isNotificationsEnabled());

        return config;
    }
}