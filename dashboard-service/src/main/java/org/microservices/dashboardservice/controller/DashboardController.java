package org.microservices.dashboardservice.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import org.microservices.dashboardservice.service.DashboardService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

  private final DashboardService service;
  private final String adminKey;

  public DashboardController(DashboardService service,
                             @Value("${dashboard.admin-key:admin123}") String adminKey) {
    this.service = service;
    this.adminKey = adminKey;
  }

  /** Raccourci : /dashboard ouvre la page du tableau de bord. */
  @GetMapping({"/dashboard", "/dashboard/"})
  public ResponseEntity<Void> home() {
    return ResponseEntity.status(HttpStatus.FOUND)
        .header(HttpHeaders.LOCATION, "/dashboard/index.html").build();
  }

  @GetMapping("/dashboard/stats")
  public ResponseEntity<?> stats(@RequestHeader(value = "X-Admin-Key", required = false) String key) {
    if (!authorized(key)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "Clé administrateur invalide"));
    }
    return ResponseEntity.ok(service.compute());
  }

  private boolean authorized(String key) {
    return key != null && MessageDigest.isEqual(
        key.getBytes(StandardCharsets.UTF_8), adminKey.getBytes(StandardCharsets.UTF_8));
  }
}
