package com.eventsphere.integration.stripe;

import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class StripeCheckoutService {

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    @Value("${eventsphere.frontend-url}")
    private String frontendUrl;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    /**
     * Creates a Stripe Checkout Session for the booking.
     * 
     * @param bookingId The internal booking UUID.
     * @param eventTitle The title of the event to show on Stripe.
     * @param totalAmount The total amount in USD (or applicable currency).
     * @return The created Stripe Session.
     */
    public Session createCheckoutSession(String bookingId, String eventTitle, BigDecimal totalAmount) throws Exception {
        // Stripe APIs require all amounts to be specified in the smallest currency unit (cents/cents-equivalent)
        long amountInCents = totalAmount.multiply(new BigDecimal(100)).longValue();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                // We pass bookingId via client_reference_id for potential webhook usage later,
                // and append session_id to the success URL for client-side verification.
                .setClientReferenceId(bookingId)
                .setSuccessUrl(frontendUrl + "/attendee/checkout/success?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(frontendUrl + "/attendee/checkout/cancel") // Optional cancel route
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("lkr") // Sri Lankan Rupee
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Tickets for " + eventTitle)
                                                                .build())
                                                .build())
                                .build())
                .build();

        return Session.create(params);
    }
}
