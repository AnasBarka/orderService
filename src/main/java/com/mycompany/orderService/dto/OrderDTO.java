package com.mycompany.orderService.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

    private Long id_order;
    private LocalDate date;
    private String status;
    private double total_amount;
    private List<OrderLineDTO> orderLines;
}
