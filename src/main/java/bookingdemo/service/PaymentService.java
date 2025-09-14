package bookingdemo.service;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    public boolean addPaymentCard(String cardInfo) {
        return true;
    }

    public boolean paymentCharge(String userId, double amount) {
        return true;
    }
}
