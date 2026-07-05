package com.pricing.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PricingDeltaDTO {

    private String segmentId;
    private String changeType;
    private String field;
    private String oldValue;
    private String newValue;
    private BigDecimal percentChange;
    private BigDecimal absoluteChange;
}
