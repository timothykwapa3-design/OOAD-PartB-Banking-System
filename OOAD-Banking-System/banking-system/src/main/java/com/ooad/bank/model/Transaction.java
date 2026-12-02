package com.ooad.bank.model;
import java.math.BigDecimal;
public record Transaction(long id,long accountId,String type,BigDecimal amount,String createdAt) {}
