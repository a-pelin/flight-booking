package flightbooking.payment.web;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import flightbooking.reservation.app.ReservationService;
import flightbooking.reservation.domain.Reservation;
import flightbooking.reservation.dto.ReservationDTO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {
    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    private final ReservationService reservationService;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    @PostMapping("/create-checkout-session")
    public ResponseEntity<Map<String, String>> createCheckoutSession(@RequestBody ReservationDTO dto) throws StripeException {

        Reservation reservation = reservationService.getReservationById(dto.getReservationId());
        ReservationDTO savedReservation = reservationService.getReservationDTOById(dto.getReservationId());

        String successUrl = UriComponentsBuilder
                .fromHttpUrl(frontendBaseUrl)
                .path("/payment-success")
                .queryParam("reservationId", savedReservation.getReservationId())
                .toUriString();

        String cancelUrl = UriComponentsBuilder
                .fromHttpUrl(frontendBaseUrl)
                .path("/payment-cancel")
                .toUriString();

        long unitAmount = Math.round(reservation.getFlight().getPrice() * 100);
        List<SessionCreateParams.LineItem> lineItems = List.of(
                SessionCreateParams.LineItem.builder()
                        .setQuantity((long) savedReservation.getNumOfSeats())
                        .setPriceData(
                                SessionCreateParams.LineItem.PriceData.builder()
                                        .setCurrency("RON")
                                        .setUnitAmount(unitAmount)
                                        .setProductData(
                                                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                        .setName("Bilet avion")
                                                        .build()
                                        ).build()
                        ).build()
        );

        SessionCreateParams params = SessionCreateParams.builder()
                .addAllLineItem(lineItems)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .setClientReferenceId(savedReservation.getReservationId().toString())
                .putMetadata("reservationId", savedReservation.getReservationId().toString())
                .setPaymentIntentData(
                        SessionCreateParams.PaymentIntentData.builder()
                                .putMetadata("reservationId", savedReservation.getReservationId().toString())
                                .build()
                )
                .build();

        Session session = Session.create(params);

        Map<String, String> response = new HashMap<>();
        response.put("checkoutUrl", session.getUrl());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody String payload,
                                                @RequestHeader(name = "Stripe-Signature", required = false) String sigHeader) {
        if (sigHeader == null || sigHeader.isBlank()) {
            return ResponseEntity.badRequest().body("Missing Stripe-Signature header");
        }

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

            switch (event.getType()) {
                case "checkout.session.completed" -> {
                    Session session = (Session) event.getDataObjectDeserializer()
                            .getObject().orElse(null);

                    if (session == null) {
                        return ResponseEntity.badRequest().body("No session object in event");
                    }
                    String ref = session.getClientReferenceId();
                    if (ref == null || ref.isBlank()) {
                        Map<String, String> md = session.getMetadata();
                        ref = (md != null) ? md.get("reservationId") : null;
                    }

                    if (ref == null || ref.isBlank()) {
                        return ResponseEntity.badRequest().body("Missing reservationId in session");
                    }

                    Long reservationId = Long.parseLong(ref);
                    reservationService.markAsPaid(reservationId);
                }
                default -> {
                }
            }

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Webhook error: " + e.getMessage());
        }
    }
}
