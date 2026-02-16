package com.mikkito.administrator.mailing.executor.sender.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendResult {

    private SendStatus status;

    private DeliveryErrorType errorType;

    private String errorMessage;

    private String externalMessageId;

}