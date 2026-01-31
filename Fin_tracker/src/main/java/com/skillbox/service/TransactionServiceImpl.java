package com.skillbox.service;

import com.skillbox.controller.dto.AnalyticResultDto;
import com.skillbox.controller.dto.TransactionFilterDto;
import com.skillbox.controller.option.AggregateOption;
import com.skillbox.controller.option.GroupOption;
import com.skillbox.data.model.Account;
import com.skillbox.data.model.Transaction;
import com.skillbox.data.model.TransactionType;
import com.skillbox.data.repository.AccountRepository;
import com.skillbox.data.repository.AnalyticRepository;
import com.skillbox.data.repository.TransactionRepository;
import com.skillbox.exception.InvalidInputException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;


public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository txRepo;
    private final AccountRepository accountRepo;
    private final AnalyticRepository analyticRepo;

    public TransactionServiceImpl(TransactionRepository txRepo,
                                  AccountRepository accountRepo,
                                  AnalyticRepository analyticRepo) {
        this.txRepo = Objects.requireNonNull(txRepo, "txRepo");
        this.accountRepo = Objects.requireNonNull(accountRepo, "accountRepo");
        this.analyticRepo = Objects.requireNonNull(analyticRepo, "analyticRepo");
    }


    @Override
    public Map<String, Object> analyze(TransactionFilterDto filter, GroupOption groupOption, AggregateOption aggregateOption) {
        if (filter == null) throw new InvalidInputException("Filter is required");
        if (groupOption == null) groupOption = GroupOption.NONE;
        if (aggregateOption == null) aggregateOption = AggregateOption.SUM;

        List<Transaction> all = txRepo.findAll();

        var pred = filter.toPredicate(accountId -> accountRepo.findById(accountId));
        List<Transaction> filtered = all.stream().filter(pred).collect(Collectors.toList());

        BiFunction<Transaction, Account, String> grouper = groupOption.grouper();
        Map<String, List<Transaction>> grouped = new LinkedHashMap<>();
        for (Transaction tx : filtered) {
            Account acc = accountRepo.findById(tx.getAccountId()).orElse(null);
            String key = grouper.apply(tx, acc);
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(tx);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        for (var entry : grouped.entrySet()) {
            String key = entry.getKey();
            List<Transaction> list = entry.getValue();
            if (aggregateOption == null) aggregateOption = AggregateOption.SUM;

            switch (aggregateOption) {
                case COUNT:
                    result.put(key, (long) list.size());
                    break;

                case AVERAGE:
                    BigDecimal sum = list.stream()
                            .map(this::effectiveAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal avg = list.isEmpty()
                            ? BigDecimal.ZERO
                            : sum.divide(BigDecimal.valueOf(list.size()), 10, RoundingMode.HALF_UP);
                    result.put(key, avg);
                    break;

                case SUM:
                default:
                    BigDecimal s = list.stream()
                            .map(this::effectiveAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .setScale(2, RoundingMode.HALF_UP);
                    result.put(key, s);
                    break;
            }
        }
        return result;
    }


    private BigDecimal effectiveAmount(Transaction tx) {
        if (tx == null || tx.getAmount() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        try {
            TransactionType type = tx.getType();
            if (type == null) return tx.getAmount().setScale(2, RoundingMode.HALF_UP);

            switch (type) {
                case TAXABLE: {
                    BigDecimal rate = tx.getTaxRate() == null ? BigDecimal.ZERO : tx.getTaxRate();
                    return tx.getAmount().subtract(tx.getAmount().multiply(rate)).setScale(2, RoundingMode.HALF_UP);
                }
                case FOREIGN_CURRENCY: {
                    BigDecimal fx = tx.getFxRate() == null ? BigDecimal.ONE : tx.getFxRate();
                    return tx.getAmount().multiply(fx).setScale(2, RoundingMode.HALF_UP);
                }
                default: {
                    // REGULAR, COMMENTABLE, RECURRENT (MVP) -> исходная сумма
                    return tx.getAmount().setScale(2, RoundingMode.HALF_UP);
                }
            }
        } catch (Exception e) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
    }


    @Override
    public void saveAnalysis(Map<String, Object> data,
                             TransactionFilterDto filter,
                             GroupOption groupOption,
                             AggregateOption aggregateOption,
                             Path outputPath) {
        if (outputPath == null) {
            throw new IllegalArgumentException("outputPath is null");
        }
        AnalyticResultDto dto = new AnalyticResultDto();
        LocalDateTime now = LocalDateTime.now();
        int[] dateArr = new int[]{
                now.getYear(), now.getMonthValue(), now.getDayOfMonth(),
                now.getHour(), now.getMinute(), now.getSecond(), now.getNano()
        };
        dto.setDateArray(dateArr);
        dto.setGroupOption(groupOption == null ? GroupOption.NONE.getDescription() : groupOption.getDescription());
        dto.setAggregateOption(aggregateOption == null ? AggregateOption.SUM.getDescription() : aggregateOption.getDescription());
        dto.setFilterDescription(filter == null ? "" : filter.describe());
        dto.setData(data == null ? Collections.emptyMap() : data);
        analyticRepo.save(dto, outputPath);
    }
}