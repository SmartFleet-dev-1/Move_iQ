package com.edutech.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin("*")
public class PaymentController {

    /*
     * 🎯 DUMMY PAYMENT GATEWAY
     * Simulates Razorpay-like payment for demo purposes.
     * No real money is charged.
     */

    // Create dummy order
    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> request) {

        String plan = (String) request.getOrDefault("plan", "SmartFleet Pro");
        int amount = 999;

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", "order_" + UUID.randomUUID().toString().substring(0, 12));
        response.put("amount", amount);
        response.put("currency", "INR");
        response.put("plan", plan);
        response.put("status", "created");
        response.put("gateway", "SmartFleet Pay");

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  💳 PAYMENT ORDER CREATED             ║");
        System.out.println("║  Order: " + response.get("orderId"));
        System.out.println("║  Amount: ₹" + amount);
        System.out.println("║  Status: CREATED");
        System.out.println("╚══════════════════════════════════════╝");

        return ResponseEntity.ok(response);
    }

    // Verify dummy payment
    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, Object> request) {

        String orderId = (String) request.getOrDefault("orderId", "");
        String paymentId = (String) request.getOrDefault("paymentId", "");

        Map<String, Object> response = new HashMap<>();
        response.put("verified", true);
        response.put("orderId", orderId);
        response.put("paymentId", paymentId);
        response.put("message", "Payment verified successfully");
        response.put("status", "PAID");

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  ✅ PAYMENT VERIFIED                  ║");
        System.out.println("║  Order: " + orderId);
        System.out.println("║  Payment: " + paymentId);
        System.out.println("║  Status: PAID");
        System.out.println("╚══════════════════════════════════════╝");

        return ResponseEntity.ok(response);
    }
}