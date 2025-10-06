package com.devsu.hackerearth.backend.account.service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.account.exception.InsufficientBalanceException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.gateway.ClientServiceGateway;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientLookupDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;
import com.devsu.hackerearth.backend.account.util.TransactionMapper;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final String TYPE_DEBIT = "DEBITO";
    private static final String TYPE_CREDIT = "CREDITO";

    private final AccountRepository accountRepository;
    private final ClientServiceGateway clientServiceGateway;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);

    public TransactionServiceImpl(AccountRepository accountRepository,
            ClientServiceGateway clientServiceGateway,
            TransactionRepository transactionRepository,
            TransactionMapper transactionMapper) {
        this.accountRepository = accountRepository;
        this.clientServiceGateway = clientServiceGateway;
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getAll() {
        return transactionRepository.findAll().stream()
                .map(transactionMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionDto getById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transacción no encontrada con ID: " + id));
        return transactionMapper.toDto(transaction);
    }

    @Override
    @Transactional
    public TransactionDto create(TransactionDto transactionDto) {

        // 1. Obtener la cuenta para calcular el saldo
        Account account = accountRepository.findById(transactionDto.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada para la transacción."));

        // 2. Determinar el saldo inicial para el cálculo
        // Si no hay transacciones previas, el saldo inicial es el initialAmount de la
        // cuenta
        TransactionDto lastTransaction = getLastByAccountId(account.getId());
        double currentBalance = lastTransaction != null ? lastTransaction.getBalance() : account.getInitialAmount();

        double transactionAmount = transactionDto.getAmount();

        // 3. Validar y calcular el nuevo saldo
        double newBalance;
        String movementType;

        if (transactionAmount > 0) { // CREDITO (Depósito)
            movementType = TYPE_CREDIT;
            newBalance = currentBalance + transactionAmount;
        } else if (transactionAmount < 0) { // DEBITO (Retiro)
            movementType = TYPE_DEBIT;

            // F3: Validación de Saldo Insuficiente
            if (currentBalance + transactionAmount < 0) {
                throw new InsufficientBalanceException("Saldo no disponible.");
            }
            newBalance = currentBalance + transactionAmount;
        } else {
            // Movimiento de 0.0, simplemente se retorna un error o un mensaje.
            // Para simplificar, asumimos que no se permite.
            throw new IllegalArgumentException("El monto de la transacción debe ser diferente de cero.");
        }

        // 4. Crear la Entidad Transacción (F2)
        Transaction transaction = transactionMapper.toEntity(transactionDto);
        transaction.setDate(new Date()); // Registrar la fecha actual
        transaction.setBalance(newBalance); // Registrar el nuevo saldo
        transaction.setType(movementType); // Registrar el tipo de movimiento

        Transaction savedTransaction = transactionRepository.save(transaction);

        return transactionMapper.toDto(savedTransaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(
            Long clientId, Date dateTransactionStart, Date dateTransactionEnd) {

        // 1. Obtener Cuentas por Client ID (DB Local)
        List<Account> accounts = accountRepository.findByClientId(clientId);

        if (accounts.isEmpty()) {
            throw new ResourceNotFoundException("No se encontraron cuentas para el Cliente ID: " + clientId);
        }

        List<Long> accountIds = accounts.stream()
                .map(Account::getId)
                .collect(Collectors.toList());
        logger.info("Se encontró cuentas: {}", accountIds);

        // Mapear cuentas para acceso rápido por ID (O(1) lookups)
        Map<Long, Account> accountMap = accounts.stream()
                .collect(Collectors.toMap(Account::getId, Function.identity()));

        // 2. Obtención Asíncrona del Nombre del Cliente (Comunicación
        // Feign/CompletableFuture)
        CompletableFuture<ClientLookupDto> clientFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return clientServiceGateway.getClientDetails(clientId);
            } catch (Exception e) {
                // Si la comunicación con el servicio de clientes falla, lanzamos una excepción
                // clara
                throw new ResourceNotFoundException(
                        "Error al obtener datos del cliente o cliente no encontrado: " + clientId);
            }
        });

        // 3. Obtención de Transacciones Crudas usando el Query Method (DB Local)
        List<Transaction> transactions = transactionRepository
                .findByAccountIdInAndDateBetweenOrderByAccountIdAscDateAsc(
                        accountIds,
                        dateTransactionStart,
                        dateTransactionEnd);

        logger.info("Se encontró transactions: {}", transactions);

        // 4. Consolidar Resultados
        ClientLookupDto clientDetails;
        try {
            clientDetails = clientFuture.get(); // Espera el resultado asíncrono
        } catch (Exception e) {
            // Error en la espera, aunque el error de Feign ya debería haber sido lanzado en
            // el paso 2
            throw new RuntimeException("Error fatal en la comunicación asíncrona con el servicio de clientes.", e);
        }

        final String clientName = clientDetails.getName();

        logger.info("Se encontró clientId: {} clientName: {}", clientDetails.getId(), clientDetails.getName());
        // 5. Mapear transacciones crudas a BankStatementDto, inyectando datos de
        // Account y Client
        return transactions.stream()
                .map(t -> {
                    Account account = accountMap.get(t.getAccountId());

                    // Mapeo manual al DTO (llenando todos los campos necesarios para el reporte F4)
                    BankStatementDto dto = new BankStatementDto(
                            t.getDate(),
                            clientName,
                            account.getNumber(),
                            account.getType(),
                            account.getInitialAmount(),
                            account.isActive(),
                            t.getType(), // transactionType
                            t.getAmount(),
                            t.getBalance());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionDto getLastByAccountId(Long accountId) {
        Transaction lastTransaction = transactionRepository.findTopByAccountIdOrderByDateDesc(accountId)
                .orElse(null);
        return lastTransaction != null ? transactionMapper.toDto(lastTransaction) : null;

    }

}
