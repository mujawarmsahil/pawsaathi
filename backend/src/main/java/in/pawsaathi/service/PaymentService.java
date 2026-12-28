package in.pawsaathi.service;

import in.pawsaathi.model.PaymentOrderResponse;
import in.pawsaathi.model.VerifyPaymentRequest;

public interface PaymentService {
    PaymentOrderResponse createOrder(long customerId, long bookingId);

    long verify(long customerId, VerifyPaymentRequest request);

    boolean receiveWebhook(String eventId, String signature, String rawBody);
}
