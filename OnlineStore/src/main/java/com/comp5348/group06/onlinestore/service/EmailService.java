package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.repository.EmailRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final EmailRepository emailRepository;

    @Autowired
    public EmailService(EmailRepository emailRepository){
        this.emailRepository = emailRepository;
    }

    // TODO: create and send order failure notification
    @Transactional
    public void sendOrderFailureEmail() {
    }

    // TODO: create and send delivery notification
    @Transactional
    public void sendDeliveryEmail() {
    }

    // TODO: create and send refund status notification
    @Transactional
    public void sendRefundStatusEmail() {
    }
}
