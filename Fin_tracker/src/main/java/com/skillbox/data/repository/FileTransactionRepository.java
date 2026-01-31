package com.skillbox.data.repository;

import com.skillbox.data.model.Transaction;
import com.skillbox.data.model.TransactionType;
import com.skillbox.data.model.RecurrencePattern;
import com.skillbox.exception.DataReadException;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class FileTransactionRepository implements TransactionRepository {

    private final List<Transaction> transactions = new ArrayList<>();
    private final DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public FileTransactionRepository(Path file) {
        load(file);
    }

    private void load(Path file) {
        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line;
            int ln = 0;
            while ((line = br.readLine()) != null) {
                ln++;
                String s = line.trim();
                if (s.isEmpty()) continue;
                String[] p = s.split(",", 7);
                if (p.length < 6) {
                    System.err.println("Skipping invalid transaction line " + ln + ": " + s);
                    continue;
                }
                try {
                    long accountId = Long.parseLong(p[0].trim());
                    long txId = Long.parseLong(p[1].trim());
                    LocalDateTime dt = LocalDateTime.parse(p[2].trim(), dtf);
                    String category = p[3].trim();
                    BigDecimal amount = new BigDecimal(p[4].trim());
                    String typeStr = p[5].trim();
                    String extras = p.length >= 7 ? p[6].trim() : "";

                    Transaction tx = new Transaction();
                    tx.setAccountId(accountId);
                    tx.setTransactionId(txId);
                    tx.setDateTime(dt);
                    tx.setCategory(category);
                    tx.setAmount(amount);

                    TransactionType tt = TransactionType.fromString(typeStr);
                    tx.setType(tt);


                    if (tt == TransactionType.TAXABLE && !extras.isBlank()) {
                        try {
                            tx.setTaxRate(new BigDecimal(extras.trim()));
                        } catch (Exception ignore) {
                            System.err.println("Bad tax rate at line " + ln + ": " + extras);
                        }
                    } else if (tt == TransactionType.FOREIGN_CURRENCY && !extras.isBlank()) {
                        try {
                            tx.setFxRate(new BigDecimal(extras.trim()));
                        } catch (Exception ignore) {
                            System.err.println("Bad fx rate at line " + ln + ": " + extras);
                        }
                    } else if (tt == TransactionType.RECURRENT && !extras.isBlank()) {
                        String[] ex = extras.split(";");
                        if (ex.length >= 1) {
                            RecurrencePattern rp = RecurrencePattern.fromString(ex[0].trim());
                            tx.setRecurrencePattern(rp != null ? rp : null);
                        }
                        if (ex.length >= 2) {
                            try {
                                tx.setRecurrenceCount(Integer.parseInt(ex[1].trim()));
                            } catch (Exception ignore) {
                                System.err.println("Bad recurrence count at line " + ln + ": " + ex[1]);
                            }
                        }
                    } else if (tt == TransactionType.COMMENTABLE && !extras.isBlank()) {
                        String[] com = extras.split(";");
                        List<String> list = new ArrayList<>();
                        for (String c : com) if (!c.isBlank()) list.add(c.trim());
                        tx.setComments(list);
                    }

                    transactions.add(tx);
                } catch (Exception ex) {
                    System.err.println("Skipping bad transaction line " + ln + ": " + s + " -> " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            throw new DataReadException("Cannot read transactions file: " + file, e);
        }
    }

    @Override
    public List<Transaction> findAll() {
        return Collections.unmodifiableList(transactions);
    }
}