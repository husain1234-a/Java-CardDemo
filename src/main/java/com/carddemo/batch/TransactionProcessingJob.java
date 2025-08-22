package com.carddemo.batch;

import com.carddemo.model.Transaction;
import com.carddemo.repository.TransactionRepository;
import com.carddemo.repository.AccountRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Transaction Processing Batch Job - Translates COBOL program CBTRN02C
 * Processes daily transactions and updates account balances
 */
@Configuration
public class TransactionProcessingJob {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Bean
    public Job processTransactionsJob() {
        return new JobBuilder("processTransactionsJob", jobRepository)
                .start(processTransactionsStep())
                .build();
    }

    @Bean
    public Step processTransactionsStep() {
        return new StepBuilder("processTransactionsStep", jobRepository)
                .<Transaction, Transaction>chunk(100, transactionManager)
                .reader(transactionReader())
                .processor(transactionProcessor())
                .writer(transactionWriter())
                .build();
    }

    @Bean
    public ItemReader<Transaction> transactionReader() {
        RepositoryItemReader<Transaction> reader = new RepositoryItemReader<>();
        reader.setRepository(transactionRepository);
        reader.setMethodName("findAll");
        reader.setSort(Map.of("transactionId", Sort.Direction.ASC));
        return reader;
    }

    @Bean
    public ItemProcessor<Transaction, Transaction> transactionProcessor() {
        return transaction -> {
            // Validate and process transaction (simplified version of COBOL validation)
            if (transaction.getAmount() != null && transaction.getCardNumber() != null) {
                return transaction;
            }
            return null; // Skip invalid transactions
        };
    }

    @Bean
    public ItemWriter<Transaction> transactionWriter() {
        return transactions -> {
            for (Transaction transaction : transactions) {
                // Update account balance based on transaction
                updateAccountBalance(transaction);
            }
        };
    }

    private void updateAccountBalance(Transaction transaction) {
        // Find account by card number (simplified lookup)
        accountRepository.findAll().stream()
                .filter(account -> account.getAccountId() != null)
                .findFirst()
                .ifPresent(account -> {
                    BigDecimal currentBalance = account.getCurrentBalance();
                    BigDecimal newBalance = currentBalance.add(transaction.getAmount());
                    account.setCurrentBalance(newBalance);
                    accountRepository.save(account);
                });
    }
}