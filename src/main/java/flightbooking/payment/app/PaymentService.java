package flightbooking.payment.app;

import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class PaymentService {
    public boolean processPayment(Long reservationId, float amount) {
        return new Random().nextInt(100) < 60;
    }
}
