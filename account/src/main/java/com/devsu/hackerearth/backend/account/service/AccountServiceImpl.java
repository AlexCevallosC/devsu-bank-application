package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.gateway.ClientServiceGateway;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientLookupDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.util.AccountMapper;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final ClientServiceGateway clientServiceGateway;

    public AccountServiceImpl(AccountRepository accountRepository,
            AccountMapper accountMapper,
            ClientServiceGateway clientServiceGateway) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
        this.clientServiceGateway = clientServiceGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> getAll() {
        return accountRepository.findAll().stream()
                .map(accountMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDto getById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with ID: " + id));
        return accountMapper.toDto(account);
    }

    @Override
    @Transactional
    public AccountDto create(AccountDto accountDto) {
        Long clientId = accountDto.getClientId();

        // 1. Iniciar la verificación asíncrona del cliente
        // Usamos CompletableFuture.supplyAsync para evitar bloquear el hilo de la API
        // mientras esperamos la red
        CompletableFuture<ClientLookupDto> clientFuture = CompletableFuture.supplyAsync(() -> {
            // La implementación de getClientDetails con RestTemplate puede lanzar
            // ResourceNotFoundException
            return clientServiceGateway.getClientDetails(clientId);
        });

        // 2. Bloquear y validar la existencia del cliente
        try {
            // Intentamos obtener el resultado. Si la llamada falla (404, conexión), lanza
            // una excepción.
            clientFuture.get();
            // Si llega aquí, el cliente existe (la llamada fue exitosa).

        } catch (Exception e) {
            // Desenvolvemos las excepciones. Si getClientDetails lanzó
            // ResourceNotFoundException,
            // la volvemos a lanzar directamente al ControllerAdvice.
            if (e.getCause() instanceof ResourceNotFoundException) {
                throw (ResourceNotFoundException) e.getCause();
            }
            // Para otros errores (conexión, 500), lanzamos una RuntimeException.
            throw new RuntimeException("Fallo al validar la existencia del cliente con ID: " + clientId, e);
        }

        // 3. Crear y guardar la cuenta si la validación es exitosa
        Account account = accountMapper.toEntity(accountDto);

        // Lógica de negocio: Asignar número de cuenta, validar InitialAmount, etc.

        Account savedAccount = accountRepository.save(account);

        // 4. Retornar el DTO mapeado
        return accountMapper.toDto(savedAccount);
    }

    @Override
    @Transactional
    public AccountDto update(AccountDto accountDto) {
        Account existingAccount = accountRepository.findById(accountDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with ID: " + accountDto.getId()));

        Account updatedAccount = accountMapper.updateEntityFromDto(accountDto, existingAccount);

        Account savedAccount = accountRepository.save(updatedAccount);
        return accountMapper.toDto(savedAccount);
    }

    @Override
    @Transactional
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        Account existingAccount = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + id));
        existingAccount.setActive(partialAccountDto.isActive());
        Account savedAccount = accountRepository.save(existingAccount);
        return accountMapper.toDto(savedAccount);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new ResourceNotFoundException("Account not found with ID: " + id);
        }
        accountRepository.deleteById(id);
    }

}
