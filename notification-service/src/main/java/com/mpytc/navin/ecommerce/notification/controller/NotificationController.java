package com.mpytc.navin.ecommerce.notification.controller;

import com.mpytc.navin.ecommerce.notification.dto.NotificationDto;
import org.apache.rocketmq.common.message.MessageConst;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notification")
public class NotificationController {


    private final RocketMQTemplate rocketMQTemplate;

    public NotificationController(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public NotificationDto sent(

            @RequestBody NotificationDto notificationDto )
    {

        notificationDto.setKey(UUID.randomUUID().toString());
        Message<NotificationDto> message = MessageBuilder.withPayload(notificationDto)
                .setHeader(MessageConst.PROPERTY_KEYS,notificationDto.getKey())
                .setHeader(MessageConst.PROPERTY_TAGS,"created")
                .build();

        rocketMQTemplate.syncSend(
                "ecommerce_notification:created",message);

        return notificationDto;
    }

}
