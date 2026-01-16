package com.spandev.dating.service.util;

import com.google.common.net.InetAddresses;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class IpAddressExtractor {

    private static final List<String> IP_HEADERS = Arrays.asList(
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
    );

    /**
     * Получает реальный IP клиента с учётом прокси/балансировщиков
     */
    public String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "0.0.0.0";
        }

        // 1. Проверяем все возможные заголовки
        for (String header : IP_HEADERS) {
            String ip = request.getHeader(header);
            if (isValidIp(ip)) {
                log.debug("Found IP in header {}: {}", header, ip);
                return extractFirstIp(ip);
            }
        }

        // 2. Fallback на remote address
        String remoteAddr = request.getRemoteAddr();
        log.debug("Using remote address: {}", remoteAddr);
        return remoteAddr;
    }

    /**
     * Извлекает первый IP из строки (могут быть через запятую)
     */
    private String extractFirstIp(String ipHeader) {
        if (ipHeader == null || ipHeader.isEmpty()) {
            return null;
        }

        // X-Forwarded-For: client, proxy1, proxy2
        String[] ips = ipHeader.split(",");
        String firstIp = ips[0].trim();

        // Убираем порт если есть
        if (firstIp.contains(":")) {
            firstIp = firstIp.split(":")[0];
        }

        return firstIp;
    }

    /**
     * Валидация IP адреса
     */
    private boolean isValidIp(String ip) {
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            return false;
        }

        try {
            // Проверяем IPv4/IPv6
            if (ip.contains(",")) {
                // Берем первый IP из списка
                String firstIp = extractFirstIp(ip);
                return InetAddresses.isInetAddress(firstIp);
            }
            return InetAddresses.isInetAddress(ip);
        } catch (Exception e) {
            log.warn("Invalid IP address: {}", ip, e);
            return false;
        }
    }

    /**
     * Определяет является ли IP частным/локальным
     */
    public boolean isPrivateIp(String ip) {
        try {
            InetAddress inetAddress = InetAddress.getByName(ip);
            return inetAddress.isSiteLocalAddress() ||
                    inetAddress.isLoopbackAddress() ||
                    inetAddress.isAnyLocalAddress() ||
                    inetAddress.isLinkLocalAddress();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Определяет тип IP (IPv4/IPv6)
     */
    public String getIpType(String ip) {
        if (ip == null) return "unknown";

        if (ip.contains(":")) {
            return "ipv6";
        } else if (ip.matches("\\d+\\.\\d+\\.\\d+\\.\\d+")) {
            return "ipv4";
        } else {
            return "unknown";
        }
    }
}
