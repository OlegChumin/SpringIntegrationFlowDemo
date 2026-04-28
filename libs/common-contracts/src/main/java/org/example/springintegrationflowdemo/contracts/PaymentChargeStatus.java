package org.example.springintegrationflowdemo.contracts;

/**
 * Результат попытки списания средств.
 */
public enum PaymentChargeStatus {

    /**
     * Списание выполнено успешно.
     */
    CHARGED,

    /**
     * Списание отклонено по бизнес-причине.
     */
    DECLINED
}
