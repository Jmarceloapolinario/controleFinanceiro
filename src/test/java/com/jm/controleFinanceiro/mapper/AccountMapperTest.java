package com.jm.controleFinanceiro.mapper;

import com.jm.controleFinanceiro.controller.request.AccountRequest;
import com.jm.controleFinanceiro.controller.response.AccountResponse;
import com.jm.controleFinanceiro.model.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountMapperTest {

    private final AccountMapper accountMapper = Mappers.getMapper(AccountMapper.class);

    @Test
    @DisplayName("toAccountResponse should map Account to AccountResponse correctly")
    void toAccountResponse() {

        Account account = Account.builder()
                .id(1L)
                .name("Test Account")
                .balance(BigDecimal.valueOf(1000.00))
                .build();

        AccountResponse accountResponse = accountMapper.toAccountResponse(account);

        assertNotNull(accountResponse);

        assertEquals(account.getId(), accountResponse.getId());
        assertEquals(account.getName(), accountResponse.getName());
        assertEquals(account.getBalance(), accountResponse.getBalance());


    }

    @Test
    @DisplayName("toAccount should map AccountRequest to Account correctly")
    void toAccount() {

        AccountRequest accountRequest = AccountRequest.builder()
                .name("Test Account")
                .balance(BigDecimal.valueOf(1000.00))
                .build();

        Account account = accountMapper.toAccount(accountRequest);

        assertNotNull(account);
        assertEquals(accountRequest.getName(), account.getName());
        assertEquals(accountRequest.getBalance(), account.getBalance());

    }
}