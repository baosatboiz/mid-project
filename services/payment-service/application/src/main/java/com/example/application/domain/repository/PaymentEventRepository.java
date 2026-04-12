package com.example.application.domain.repository;

import com.example.application.domain.model.PaymentEvent;

public interface PaymentEventRepository {
    PaymentEvent save(PaymentEvent event);
}
