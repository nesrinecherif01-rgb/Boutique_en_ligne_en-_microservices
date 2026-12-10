package org.microservices.dashboardservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderDto(Long id, Long customerId, String createdAt, double total,
                       String status, String failureReason, List<ItemDto> items) {

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record ItemDto(Long productId, int quantity, double unitPrice) { }
}
