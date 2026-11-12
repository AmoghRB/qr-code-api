package edu.msrit.qr;

import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.LivenessState;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints to show the Kubernetes probes working. Only switched on when
 * DEMO_ADMIN_ENDPOINTS=true (set in the ConfigMap).
 */
@RestController
@RequestMapping("/admin")
@ConditionalOnProperty(name = "demo.admin-endpoints", havingValue = "true")
public class ProbeDemoController {

    private final ApplicationContext context;

    public ProbeDemoController(ApplicationContext context) {
        this.context = context;
    }

    /** Liveness goes DOWN, so Kubernetes restarts this container. */
    @PostMapping("/break")
    public Map<String, String> breakLiveness() {
        AvailabilityChangeEvent.publish(context, LivenessState.BROKEN);
        return Map.of("liveness", "BROKEN");
    }

    /** Readiness goes DOWN, so the Service stops sending traffic here (no restart). */
    @PostMapping("/pause")
    public Map<String, String> pause() {
        AvailabilityChangeEvent.publish(context, ReadinessState.REFUSING_TRAFFIC);
        return Map.of("readiness", "REFUSING_TRAFFIC");
    }

    /** Readiness comes back UP, so the pod rejoins the Service. */
    @PostMapping("/resume")
    public Map<String, String> resume() {
        AvailabilityChangeEvent.publish(context, ReadinessState.ACCEPTING_TRAFFIC);
        return Map.of("readiness", "ACCEPTING_TRAFFIC");
    }
}
