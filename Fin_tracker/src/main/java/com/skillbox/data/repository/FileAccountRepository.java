package com.skillbox.data.repository;

import com.skillbox.data.model.Account;
import com.skillbox.data.model.AccountType;
import com.skillbox.exception.DataReadException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


public class FileAccountRepository implements AccountRepository {

    private final Map<Long, Account> accounts = new HashMap<>();

    public FileAccountRepository(Path file) {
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
                String[] p = s.split(",", -1);
                if (p.length < 3) {
                    System.err.println("Skipping invalid account line " + ln + ": " + s);
                    continue;
                }
                try {
                    long id = Long.parseLong(p[0].trim());
                    int typeCode = Integer.parseInt(p[1].trim());
                    long userId = Long.parseLong(p[2].trim());
                    Account acc = new Account();
                    acc.setId(id);
                    acc.setType(AccountType.fromCode(typeCode));
                    acc.setUserId(userId);
                    accounts.put(id, acc);
                } catch (Exception ex) {
                    System.err.println("Skipping bad account line " + ln + ": " + s + " -> " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            throw new DataReadException("Cannot read accounts file: " + file, e);
        }
    }

    @Override
    public Optional<Account> findById(long id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public List<Account> findAll() {
        return new ArrayList<>(accounts.values());
    }
}
