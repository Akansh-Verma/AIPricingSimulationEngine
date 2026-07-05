package com.pricing.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CSVRecordDTO {

    private String segmentId;
    private String productCode;
    private BigDecimal interestRate;
    private Integer marginBp;
    private String riskCategory;
    private BigDecimal probabilityOfDefault;
    private BigDecimal lossGivenDefault;
    private BigDecimal exposureAtDefault;
    private LocalDate effectiveDate;
    private String status;
    private Map<String, String> additionalFields;

    public Map<String, String> asComparableFields() {
        Map<String, String> fields = new LinkedHashMap<>();
        if (productCode != null) {
            fields.put("PRODUCT_CODE", productCode);
        }
        if (interestRate != null) {
            fields.put("INTEREST_RATE", interestRate.stripTrailingZeros().toPlainString());
        }
        if (marginBp != null) {
            fields.put("MARGIN_BP", String.valueOf(marginBp));
        }
        if (riskCategory != null) {
            fields.put("RISK_CATEGORY", riskCategory);
        }
        if (probabilityOfDefault != null) {
            fields.put("PROBABILITY_OF_DEFAULT", probabilityOfDefault.stripTrailingZeros().toPlainString());
        }
        if (lossGivenDefault != null) {
            fields.put("LOSS_GIVEN_DEFAULT", lossGivenDefault.stripTrailingZeros().toPlainString());
        }
        if (exposureAtDefault != null) {
            fields.put("EXPOSURE_AT_DEFAULT", exposureAtDefault.stripTrailingZeros().toPlainString());
        }
        if (effectiveDate != null) {
            fields.put("EFFECTIVE_DATE", effectiveDate.toString());
        }
        if (status != null) {
            fields.put("STATUS", status);
        }
        return fields;
    }
}
