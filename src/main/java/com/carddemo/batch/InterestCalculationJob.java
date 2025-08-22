package com.carddemo.batch;

import com.carddemo.model.Account;
import com.carddemo.model.Transaction;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.TransactionRepository;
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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Interest Calculation Batch Job - Translates COBOL program CBACT04C
 * Calculates and applies interest charges to accounts
 */
@Configuration
public class InterestCalculationJob {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private static final BigDecimal MONTHLY_INTEREST_RATE = new BigDecimal("0.015"); // 1.5% monthly

    @Bean
    public Job calculateInterestJob() {
        return new JobBuilder("calculateInterestJob", jobRepository)
                .start(calculateInterestStep())
                .build();
    }

    @Bean
    public Step calculateInterestStep() {
        return new StepBuilder("calculateInterestStep", jobRepository)
                .<Account, Account>chunk(50, transactionManager)
                .reader(accountReader())
                .processor(interestProcessor())
                .writer(interestWriter())
                .build();
    }

    @Bean
    public ItemReader<Account> accountReader() {
        RepositoryItemReader<Account> reader = new RepositoryItemReader<>();
        reader.setRepository(accountRepository);
        reader.setMethodName("findAll");
        reader.setSort(Map.of("accountId", Sort.Direction.ASC));
        return reader;
    }

    @Bean
    public ItemProcessor<Account, Account> interestProcessor() {
        return account -> {
            // Calculate interest only for accounts with positive balance
            if (account.getCurrentBalance().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal interestAmount = account.getCurrentBalance()
                        .multiply(MONTHLY_INTEREST_RATE)
                        .setScale(2, RoundingMode.HALF_UP);
                
                // Create interest transaction
                createInterestTransaction(account, interestAmount);
                
                // Update account balance
                account.setCurrentBalance(account.getCurrentBalance().add(interestAmount));
                return account;
            }
            return null; // Skip accounts with zero or negative balance
        };
    }

    @Bean
    public ItemWriter<Account> interestWriter() {
        return accounts -> {
            for (Account account : accounts) {
                accountRepository.save(account);
            }
        };
    }

    private void createInterestTransaction(Account account, BigDecimal interestAmount) {
        // Generate new transaction ID
        String maxId = transactionRepository.findMaxTransactionId();
        long newId = (maxId != null) ? Long.parseLong(maxId) + 1 : 1;
        String transactionId = String.format("%016d", newId);

        Transaction interestTransaction = new Transaction();
        interestTransaction.setTransactionId(transactionId);
        interestTransaction.setTransactionTypeCode("01"); // Interest type
        interestTransaction.setCategoryCode("05"); // Interest category
        interestTransaction.setSource("System");
        interestTransaction.setDescription("Interest for account " + account.getAccountId());
        interestTransaction.setAmount(interestAmount);
        interestTransaction.setCardNumber("0000000000000000"); // System transaction
        interestTransaction.setMerchantId("0");
        interestTransaction.setMerchantName("");
        interestTransaction.setMerchantCity("");
        interestTransaction.setMerchantZip("");
        interestTransaction.setOriginalTimestamp(LocalDateTime.now());
        interestTransaction.setProcessedTimestamp(LocalDateTime.now());

        transactionRepository.save(interestTransaction);
    }
}