package com.mikkito.administrator.mailing.delivery.enums;

/**
 * Global delivery lifecycle status.
 */
public enum DeliveryStatus {

    PENDING,        // создано, но не отправлено
    SCHEDULED,      // запланировано
    PROCESSING,     // в обработке
    SENT,           // успешно доставлено
    PARTIAL,        // частично доставлено (для batch)
    FAILED,         // ошибка без retry
    RETRYING,       // повторные попытки
    DEAD,           // ушло в DLQ
    CANCELLED       // отменено
}