package com.joltbenchmark.payment.service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public class ArchiveImportCommand implements Serializable {
    private String merchantId;
    private String operator;
    private List<BigDecimal> corrections;

    public String getMerchantId() {
        return merchantId;
    }

    public String getOperator() {
        return operator;
    }

    public List<BigDecimal> getCorrections() {
        return corrections;
    }
}
