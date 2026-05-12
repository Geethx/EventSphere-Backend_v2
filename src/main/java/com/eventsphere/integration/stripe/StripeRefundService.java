package com.eventsphere.integration.stripe;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.RefundCreateParams;
import org.springframework.stereotype.Service;

@Service
public class StripeRefundService {

    /**
     * Executes a refund against an original payment intent.
     * @param paymentIntentId The Stripe Payment Intent ID
     * @param refundPercentage The percentage to refund (0.0 to 100.0)
     * @return Refund object from Stripe
     */
    public Refund refundPayment(String paymentIntentId, double refundPercentage) throws StripeException {
        if (refundPercentage <= 0.0 || refundPercentage > 100.0) {
            throw new IllegalArgumentException("Refund percentage must be greater than 0 and less than or equal to 100");
        }

        // Retrieve the payment intent to get the original amount
        PaymentIntent intent = PaymentIntent.retrieve(paymentIntentId);
        long originalAmount = intent.getAmount();

        // Calculate refund amount
        long refundAmount = (long) (originalAmount * (refundPercentage / 100.0));

        RefundCreateParams params = RefundCreateParams.builder()
                .setPaymentIntent(paymentIntentId)
                .setAmount(refundAmount)
                .build();

        return Refund.create(params);
    }
}
