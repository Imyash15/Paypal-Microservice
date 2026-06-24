package com.paypal.transaction_service.sercvice;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.paypal.transaction_service.entity.Transaction;

import java.util.List;

public interface TransactionService {

    Transaction createTransaction(Transaction transaction) throws JsonProcessingException;

    List<Transaction> getAllTransactions();
}
