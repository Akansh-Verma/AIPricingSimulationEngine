package com.pricing.common.constants;

public final class PricingConstants {

    public static final long MAX_FILE_SIZE_BYTES = 500L * 1024 * 1024;
    public static final double PARSE_ERROR_THRESHOLD = 0.05;
    public static final int TOP_DELTA_SEGMENTS = 10;
    public static final String DEFAULT_USER = "system";

    public static final String[] TRIAD_HEADERS = {
            "SEGMENT_ID", "PRODUCT_CODE", "INTEREST_RATE", "MARGIN_BP",
            "EFFECTIVE_DATE", "STATUS"
    };

    public static final String[] PRF_HEADERS = {
            "SEGMENT_ID", "RISK_CATEGORY", "PROBABILITY_OF_DEFAULT", "LOSS_GIVEN_DEFAULT",
            "EXPOSURE_AT_DEFAULT", "EFFECTIVE_DATE", "STATUS"
    };

    private PricingConstants() {
    }
}
