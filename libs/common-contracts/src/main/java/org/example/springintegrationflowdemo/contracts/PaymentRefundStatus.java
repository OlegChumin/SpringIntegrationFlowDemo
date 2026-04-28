package org.example.springintegrationflowdemo.contracts;

/**
 * Результат попытки возврата средств.
 */
public enum PaymentRefundStatus {

    /**
     * Возврат выполнен успешно.
     */
    REFUNDED,

    /**
     * Возврат не понадобился, потому что списания не было.
     */
    SKIPPED,

    /**
     * Возврат был попытан, но завершился ошибкой.
     */
    FAILED
}
