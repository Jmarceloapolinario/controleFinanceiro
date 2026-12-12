package com.jm.controleFinanceiro.mapper;

import com.jm.controleFinanceiro.controller.request.TransactionRequest;
import com.jm.controleFinanceiro.controller.response.TransactionResponse;
import com.jm.controleFinanceiro.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionMapperTest {

    private final TransactionMapper mapper = Mappers.getMapper(TransactionMapper.class);

    @Test
    @DisplayName("toTransactionResponse should map Transaction to TransactionResponse correctly")
    void toTransactionResponse() {

        Transaction transaction = Transaction.builder()
                .id(1L)
                .description("Test Transaction")
                .amount(BigDecimal.valueOf(100.00))
                .account(null) // Assuming account is null for this test
                .category(null) // Assuming category is null for this test
                .build();

        TransactionResponse transactionResponse = mapper.toTransactionResponse(transaction);

        assertNotNull(transactionResponse);
        assertEquals(transaction.getId(), transactionResponse.getId());
        assertEquals(transaction.getDescription(), transactionResponse.getDescription());
        assertEquals(transaction.getAmount(), transactionResponse.getAmount());
        assertNull(transactionResponse.getAccountId());
        assertNull(transactionResponse.getCategoryId());

    }

    @Test
    @DisplayName("toTransaction should map TransactionRequest to Transaction correctly")
    void toTransaction() {

        TransactionRequest request = TransactionRequest.builder()
                .description("Test Transaction")
                .amount(BigDecimal.valueOf(100.00))
                .accountId(1L)
                .categoryId(2L)
                .build();

        Transaction transaction = mapper.toTransaction(request);

        assertNotNull(transaction);
        assertEquals(request.getDescription(), transaction.getDescription());
        assertEquals(request.getAmount(), transaction.getAmount());
        assertEquals(request.getAccountId(), transaction.getAccount().getId());
        assertEquals(request.getCategoryId(), transaction.getCategory().getId());

    }
}