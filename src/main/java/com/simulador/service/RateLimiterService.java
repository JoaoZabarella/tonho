package com.simulador.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Service
public class RateLimiterService {

    @Value("${rate-limit.requests-per-minute:20}")
    private int requestsPerMinute;

    // IP -> fila de timestamps das requisições no último minuto
    private final Map<String, Queue<Instant>> ipRequests = new ConcurrentHashMap<>();

    public boolean isAllowed(String ip) {
        ipRequests.computeIfAbsent(ip, k -> new ConcurrentLinkedQueue<>());
        Queue<Instant> requests = ipRequests.get(ip);

        Instant oneMinuteAgo = Instant.now().minusSeconds(60);
        requests.removeIf(t -> t.isBefore(oneMinuteAgo));

        if (requests.size() >= requestsPerMinute) {
            return false;
        }

        requests.add(Instant.now());
        return true;
    }
}
