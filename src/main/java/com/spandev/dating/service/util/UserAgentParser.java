package com.spandev.dating.service.util;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class UserAgentParser {

    public BrowserInfo parseBrowser(String userAgent) {

        if (userAgent == null) {
            return BrowserInfo.unknown();
        }

        String ua = userAgent.toLowerCase();

        BrowserInfo info = new BrowserInfo();

        // Браузер
        if (ua.contains("chrome") && !ua.contains("chromium")) {
            info.setBrowser("chrome");
        } else if (ua.contains("firefox")) {
            info.setBrowser("firefox");
        } else if (ua.contains("safari") && !ua.contains("chrome")) {
            info.setBrowser("safari");
        } else if (ua.contains("edge")) {
            info.setBrowser("edge");
        } else if (ua.contains("opera")) {
            info.setBrowser("opera");
        } else {
            info.setBrowser("other");
        }

        // Версия (упрощённо)
        String version = extractVersion(ua, info.getBrowser());
        info.setVersion(version);

        return info;
    }

    private String extractVersion(String userAgent, String browser) {
        // Упрощённая логика
        String pattern = "";
        switch (browser) {
            case "chrome":
                pattern = "chrome/([\\d.]+)";
                break;
            case "firefox":
                pattern = "firefox/([\\d.]+)";
                break;
            case "safari":
                pattern = "version/([\\d.]+)";
                break;
            default:
                return "unknown";
        }

        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(userAgent);
        return m.find() ? m.group(1) : "unknown";
    }

    @Data
    public static class BrowserInfo {

        private String browser;

        private String version;

        public static BrowserInfo unknown() {

            BrowserInfo info = new BrowserInfo();
            info.setBrowser("unknown");
            info.setVersion("unknown");
            return info;
        }
    }
}
