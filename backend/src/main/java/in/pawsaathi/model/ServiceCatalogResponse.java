package in.pawsaathi.model;

import java.math.BigDecimal;

public record ServiceCatalogResponse(
        long id, String name, String description, BigDecimal hourlyRate) {}
