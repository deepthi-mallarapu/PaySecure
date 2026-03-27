# PaySecure - Payment Gateway System

## Overview
PaySecure is a full-stack payment gateway system built using Spring Boot and Razorpay. It simulates real-world payment processing with secure verification and transaction tracking.

## Features
- Razorpay order creation
- Secure payment verification
- Transaction storage
- Fraud detection (suspicious transactions)
- Dashboard for transaction history

## Tech Stack
- Java, Spring Boot
- Razorpay API
- H2 Database
- HTML, CSS, JavaScript

## How to Run
1. Navigate to backend
2. Run: mvn spring-boot:run
3. Open frontend/index.html
4. Replace YOUR_KEY_ID with Razorpay test key

## Security
- Signature verification prevents tampering
- Backend validation ensures safe transactions