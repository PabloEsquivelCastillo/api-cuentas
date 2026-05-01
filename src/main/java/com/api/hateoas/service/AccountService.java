package com.api.hateoas.service;


import com.api.hateoas.model.Account;
import com.api.hateoas.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public List<Account> listAll(){
        return  accountRepository.findAll();
    }


    public  Account get(Integer id){
        return  accountRepository.findById(id).get();
    }

    public  Account save(Account account){
            return  accountRepository.save(account);
    }

    public void delete(Integer id){
         accountRepository.deleteById(id);
    }

    public Account depositar(float monto, Integer id){
        accountRepository.actualizarMonto(monto, id);
        return  accountRepository.findById(id).get();
    }

    public Account retirar(float monto, Integer id){
        accountRepository.actualizarMonto(-monto, id);
        return  accountRepository.findById(id).get();
    }


}
