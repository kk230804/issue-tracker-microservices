package com.khushi.bugtrail.issue;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;

/** Tells notification-service about changes, only after the database commit succeeds. */
@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final LoadBalancerClient loadBalancer;
    private final String internalKey;
    private final RestClient http;

    public NotificationClient(LoadBalancerClient loadBalancer,
                              @Value("${app.internal-key}") String internalKey) {
        this.loadBalancer = loadBalancer;
        this.internalKey = internalKey;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(2));
        this.http = RestClient.builder().requestFactory(factory).build();
    }

    @TransactionalEventListener
    public void send(IssueChanged event) {
        try {
            ServiceInstance target = loadBalancer.choose("notification-service");
            if (target == null) {
                log.warn("notification-service is not available");
                return;
            }
            http.post().uri(target.getUri() + "/internal/notifications")
                    .header("X-Internal-Key", internalKey)
                    .body(event)
                    .retrieve().toBodilessEntity();
        } catch (Exception ex) {
            // A failed notification must never break the main feature.
            log.warn("Could not send notification: {}", ex.getMessage());
        }
    }
}
