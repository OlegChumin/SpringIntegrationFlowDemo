package org.example.springintegrationflowdemo.payment.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.example.springintegrationflowdemo.contracts.PaymentChargeRequest;
import org.example.springintegrationflowdemo.contracts.PaymentChargeResponse;
import org.example.springintegrationflowdemo.contracts.PaymentChargeStatus;
import org.example.springintegrationflowdemo.contracts.PaymentRefundRequest;
import org.example.springintegrationflowdemo.contracts.PaymentRefundResponse;
import org.example.springintegrationflowdemo.contracts.PaymentRefundStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Учебная реализация платежного сервиса.
 */
@Service
public class PaymentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);

    private final Map<String, PaymentChargeRequest> successfulCharges = new ConcurrentHashMap<>();

    /**
     * Пытается списать средства.
     *
     * @param request запрос на списание
     * @return результат списания
     */
    public PaymentChargeResponse charge(PaymentChargeRequest request) {
        log.info("Charging payment for order {}", request.orderId());

        if (request.paymentToken() != null && request.paymentToken().startsWith("DECLINE")) {
            return new PaymentChargeResponse(request.orderId(), PaymentChargeStatus.DECLINED, null, "Payment token was declined");
        }

        String transactionId = "txn-" + UUID.randomUUID();
        successfulCharges.put(transactionId, request);
        return new PaymentChargeResponse(request.orderId(), PaymentChargeStatus.CHARGED, transactionId, "Payment charged");
    }

    /**
     * Пытается вернуть ранее списанные средства.
     *
     * @param request запрос на возврат
     * @return результат возврата
     */
    public PaymentRefundResponse refund(PaymentRefundRequest request) {
        log.info("Refunding payment for order {}", request.orderId());

        if (request.transactionId() == null || request.transactionId().isBlank()) {
            return new PaymentRefundResponse(request.orderId(), PaymentRefundStatus.SKIPPED, null, "Nothing to refund");
        }
        if (!successfulCharges.containsKey(request.transactionId())) {
            return new PaymentRefundResponse(request.orderId(), PaymentRefundStatus.FAILED, null, "Charge transaction was not found");
        }

        successfulCharges.remove(request.transactionId());
        return new PaymentRefundResponse(request.orderId(), PaymentRefundStatus.REFUNDED,
                "rfd-" + UUID.randomUUID(), "Payment refunded");
    }
}
