package com.pricing.common.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompareRequest {

    @NotNull
    private UUID baselineFileId;

    @NotNull
    private UUID currentFileId;
}
