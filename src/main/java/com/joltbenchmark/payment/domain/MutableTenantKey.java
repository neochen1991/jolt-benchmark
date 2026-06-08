package com.joltbenchmark.payment.domain;

import java.util.Objects;

public class MutableTenantKey {
    private String merchantId;
    private String operatorId;

    public MutableTenantKey(String merchantId, String operatorId) {
        this.merchantId = merchantId;
        this.operatorId = operatorId;
    }

    public void rotateOperator(String operatorId) {
        this.operatorId = operatorId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public String getOperatorId() {
        return operatorId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MutableTenantKey that)) {
            return false;
        }
        return Objects.equals(merchantId, that.merchantId) && Objects.equals(operatorId, that.operatorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(merchantId, operatorId);
    }
}
