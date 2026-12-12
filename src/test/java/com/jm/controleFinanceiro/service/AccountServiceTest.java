package com.jm.controleFinanceiro.service;

import com.jm.controleFinanceiro.controller.request.AccountRequest;
import com.jm.controleFinanceiro.controller.response.AccountResponse;
import com.jm.controleFinanceiro.mapper.AccountMapper;
import com.jm.controleFinanceiro.model.Account;
import com.jm.controleFinanceiro.model.Users;
import com.jm.controleFinanceiro.repository.AccountRepository;
import com.jm.controleFinanceiro.repository.CategoryRepository;
import com.jm.controleFinanceiro.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @InjectMocks
    private AccountService accountService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionService transactionService;

    @Mock
    private CategoryRepository categoryRepository;

    @Captor
    private ArgumentCaptor<Account> accountCaptor;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockAuthenticatedUser(Long userId) {
        Jwt jwt = Jwt.withTokenValue("mock-token")
                .header("alg", "none")
                .claim("id", userId)
                .build();

        Authentication authentication = Mockito.mock(Authentication.class);
        SecurityContext securityContext = Mockito.mock(SecurityContext.class);

        Mockito.when(authentication.getPrincipal()).thenReturn(jwt);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Should create a new account successfully")
    void createAccount() {
        Long userId = 1L;
        mockAuthenticatedUser(userId);

        AccountRequest accountRequest = AccountRequest.builder()
                .name("Test Account")
                .balance(BigDecimal.valueOf(1000.0))
                .build();

        Users user = new Users();
        user.setId(userId);

        Account mappedAccount = Account.builder()
                .name("Test Account")
                .balance(BigDecimal.valueOf(1000.0))
                .build();

        Account savedAccountEntity = Account.builder()
                .id(10L)
                .name("Test Account")
                .balance(BigDecimal.valueOf(1000.0))
                .user(user)
                .build();

        AccountResponse expectedResponse = AccountResponse.builder()
                .id(10L)
                .name("Test Account")
                .balance(BigDecimal.valueOf(1000.0))
                .build();

        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(accountMapper.toAccount(accountRequest)).thenReturn(mappedAccount);
        Mockito.when(accountRepository.save(mappedAccount)).thenReturn(savedAccountEntity);
        Mockito.when(accountMapper.toAccountResponse(savedAccountEntity)).thenReturn(expectedResponse);

        AccountResponse response = accountService.createAccount(accountRequest);

        assertNotNull(response);
        assertEquals(expectedResponse.getId(), response.getId());
        assertEquals(accountRequest.getName(), response.getName());
        assertEquals(accountRequest.getBalance(), response.getBalance());

        Mockito.verify(userRepository).findById(userId);
        Mockito.verify(accountMapper).toAccount(accountRequest);
        Mockito.verify(accountRepository).save(accountCaptor.capture());
        Mockito.verify(accountMapper).toAccountResponse(savedAccountEntity);

        Account capturedAccount = accountCaptor.getValue();
        assertEquals(user, capturedAccount.getUser());
    }

    @Test
    @DisplayName("Should find all accounts successfully")
    void findAll() {
    }
}