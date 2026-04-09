package com.lab.telemetry;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/routers")
public class RouterController {

    @GetMapping
    public List<String> getRouters() {
        return List.of("router-udp-01", "mock-gnmi-server");
    }

    @PostMapping("/scale")
    public String scaleRouters() {
        // Trong thực tế sẽ gọi Docker API để scale service mock-router.
        return "Not implemented yet. Imagine scaling up routers via docker swarm/k8s.";
    }
}
