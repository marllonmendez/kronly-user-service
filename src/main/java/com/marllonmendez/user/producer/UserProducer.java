package com.marllonmendez.user.producer;

import com.marllonmendez.user.dtos.EmailDTO;
import com.marllonmendez.user.dtos.UserResponseDTO;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserProducer {

    private final RabbitTemplate rabbitTemplate;

    @Value("${broker.queue.email.name}")
    private String routingKey;

    public void publishMessageEmail(UserResponseDTO userResponseDTO) {
        var emailDTO = new EmailDTO();
        emailDTO.setUserId(userResponseDTO.userId());
        emailDTO.setEmailTo(userResponseDTO.email());
        emailDTO.setSubject("Cadastro realizado com sucesso!");
        emailDTO.setText(userResponseDTO.name());

        rabbitTemplate.convertAndSend("", routingKey, emailDTO);
    }

}
