package org.microservices.dashboardservice.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "customer-service")
public interface CustomerApi {

  @GetMapping("/customers")
  List<CustomerDto> all();
}
