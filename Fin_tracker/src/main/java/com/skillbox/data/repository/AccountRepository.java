package com.skillbox.data.repository;

import com.skillbox.data.model.Account;

import java.util.List;
import java.util.Optional;


public interface AccountRepository {


    Optional<Account> findById(long id);


    List<Account> findAll();
}
