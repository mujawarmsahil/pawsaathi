package in.pawsaathi.model;

public record PaymentOrderResponse(String keyId, String orderId, long amount, String currency) {}
