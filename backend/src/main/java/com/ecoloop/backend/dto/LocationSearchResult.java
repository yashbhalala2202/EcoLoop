package com.ecoloop.backend.dto;

import java.math.BigDecimal;

public record LocationSearchResult(String displayName, BigDecimal latitude, BigDecimal longitude) {
}
