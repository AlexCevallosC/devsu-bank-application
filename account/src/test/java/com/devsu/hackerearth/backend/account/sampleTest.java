package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.account.controller.AccountController;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.service.AccountService;

@SpringBootTest
public class sampleTest {

    private AccountService accountService;
    private AccountController accountController; // = new AccountController(accountService);

    private final Long ACCOUNT_ID = 1L;
    private final Long CLIENT_ID = 100L;
    private AccountDto testAccount;
    private List<AccountDto> accountList;

    @BeforeEach
    void setUp() {
        accountService = mock(AccountService.class);
        accountController = new AccountController(accountService);

        testAccount = new AccountDto(ACCOUNT_ID, "475896", "Ahorros", 100.00, true, CLIENT_ID);
        accountList = Arrays.asList(
                testAccount,
                new AccountDto(2L, "225487", "Corriente", 500.00, true, CLIENT_ID));
    }

    @Test
    void createAccountTest() {
        // Arrange
        when(accountService.create(any(AccountDto.class))).thenReturn(testAccount);

        // Act
        ResponseEntity<AccountDto> response = accountController.create(testAccount);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(testAccount, response.getBody());
        verify(accountService, times(1)).create(any(AccountDto.class));
    }

    @Test
    void getAllAccountsTest() {
        // Arrange
        when(accountService.getAll()).thenReturn(accountList);

        // Act
        ResponseEntity<List<AccountDto>> response = accountController.getAll();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(accountService, times(1)).getAll();
    }

    @Test
    void getAccountByIdTest() {
        // Arrange
        when(accountService.getById(ACCOUNT_ID)).thenReturn(testAccount);

        // Act
        ResponseEntity<AccountDto> response = accountController.get(ACCOUNT_ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testAccount, response.getBody());
        verify(accountService, times(1)).getById(ACCOUNT_ID);
    }

    @Test
    void updateAccountTest() {
        // Arrange
        AccountDto updatedData = new AccountDto(ACCOUNT_ID, "475896", "Corriente", 150.00, false, CLIENT_ID);
        when(accountService.update(any(AccountDto.class))).thenReturn(updatedData);

        // Act
        ResponseEntity<AccountDto> response = accountController.update(ACCOUNT_ID, updatedData);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Corriente", response.getBody().getType());
        verify(accountService, times(1)).update(any(AccountDto.class));
    }

    @Test
    void partialUpdateAccountTest() {
        // Arrange
        PartialAccountDto partialData = new PartialAccountDto(false);
        AccountDto partiallyUpdated = new AccountDto(ACCOUNT_ID, "475896", "Ahorros", 100.00, false, CLIENT_ID);

        when(accountService.partialUpdate(eq(ACCOUNT_ID), any(PartialAccountDto.class))).thenReturn(partiallyUpdated);

        // Act
        ResponseEntity<AccountDto> response = accountController.partialUpdate(ACCOUNT_ID, partialData);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(false, response.getBody().isActive());
        verify(accountService, times(1)).partialUpdate(eq(ACCOUNT_ID), any(PartialAccountDto.class));
    }

    @Test
    void deleteAccountTest() {
        // Arrange
        doNothing().when(accountService).deleteById(ACCOUNT_ID);

        // Act
        ResponseEntity<Void> response = accountController.delete(ACCOUNT_ID);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(accountService, times(1)).deleteById(ACCOUNT_ID);
    }
}
