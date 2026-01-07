package com.mycompany.orderService.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderLineDTO {

    private Long idOrderLine;
    private Long productId;
    private int quantity;
    private double unitPrice;
}
