package com.wboaventura.payment_system.event;

import com.wboaventura.payment_system.service.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class UserRegisteredListener {

    private final MailService mailService;

    @Async
    @TransactionalEventListener
    public void enviar(UserRegistered event) throws Exception {
        mailService.sendVerificationEmail(event.user());
    }

}
