package com.paysecure.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import com.paysecure.model.Status;
import com.paysecure.model.Transaction;
import com.paysecure.repository.TransactionRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;

@RestController
@RequestMapping("/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    // ✅ CREATE ORDER
    @GetMapping("/create-order")
    public Map<String, Object> createOrder(@RequestParam int amount) throws Exception {

        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        JSONObject options = new JSONObject();
        options.put("amount", amount * 100);
        options.put("currency", "INR");
        options.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = client.orders.create(options);

        Transaction txn = new Transaction();

        // ✅ Fraud detection
        txn.setSuspicious(false);
        if (amount > 100000) {
            txn.setSuspicious(true);
        }

        txn.setAmount(amount);
        txn.setStatus(Status.PENDING);
        txn.setOrderId(order.get("id"));

        transactionRepository.save(txn);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.get("id"));
        response.put("amount", amount);

        return response;
    }

    // ✅ VERIFY PAYMENT (with signature validation)
    @PostMapping("/verify")
    public String verifyPayment(@RequestParam String orderId,
                                @RequestParam String paymentId,
                                @RequestParam String signature) throws Exception {

        String data = orderId + "|" + paymentId;

        String generatedSignature = hmacSHA256(data, keySecret);

        if (!generatedSignature.trim().equals(signature.trim())) {
            throw new RuntimeException("Invalid payment signature");
        }

        Transaction txn = transactionRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        txn.setPaymentId(paymentId);
        txn.setStatus(Status.SUCCESS);

        transactionRepository.save(txn);

        return "Payment Verified Successfully";
    }

    // ✅ MARK FAILED PAYMENT
    @PostMapping("/failed")
    public String markFailed(@RequestParam String orderId) {

        Transaction txn = transactionRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Not found"));

        txn.setStatus(Status.FAILED);

        transactionRepository.save(txn);

        return "Marked as failed";
    }

    // ✅ RETRY PAYMENT
    @GetMapping("/retry")
    public Transaction retryPayment(@RequestParam String orderId) {

        Transaction txn = transactionRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Not found"));

        if (txn.getStatus() == Status.SUCCESS) {
            throw new RuntimeException("Payment already completed");
        }

        if (txn.getStatus() == Status.PENDING) {
            throw new RuntimeException("Payment already in progress");
        }

        txn.setStatus(Status.PENDING);

        return transactionRepository.save(txn);
    }

    // ✅ CHECK STATUS
    @GetMapping("/status")
    public Transaction getStatus(@RequestParam String orderId) {

        return transactionRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Not found"));
    }

    // ✅ SIGNATURE GENERATION (SECURITY CORE)
    private String hmacSHA256(String data, String key) throws Exception {

        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");

        javax.crypto.spec.SecretKeySpec secretKey =
                new javax.crypto.spec.SecretKeySpec(key.getBytes(), "HmacSHA256");

        mac.init(secretKey);

        byte[] hash = mac.doFinal(data.getBytes());

        return new String(org.apache.commons.codec.binary.Hex.encodeHex(hash));
    }
    @GetMapping("/all")
public List<Transaction> getAllTransactions() {
    return transactionRepository.findAll();
}
}