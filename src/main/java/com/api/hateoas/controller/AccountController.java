package com.api.hateoas.controller;

import com.api.hateoas.model.Account;
import com.api.hateoas.model.Amount;
import com.api.hateoas.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;


    @GetMapping
    public ResponseEntity<List<Account>> listarCuentas(){
        List<Account> accounts = accountService.listAll();

        if (accounts.isEmpty()){
            return ResponseEntity.noContent().build();
        }

        for (Account account:accounts){
            account.add(linkTo(methodOn(AccountController.class).listarCuenta(account.getId())).withSelfRel());
            account.add(linkTo(methodOn(AccountController.class).depositarDinero(account.getId(), null)).withRel("depositos"));
            account.add(linkTo(methodOn(AccountController.class).listarCuentas()).withRel(IanaLinkRelations.COLLECTION));
        }

        CollectionModel<Account> modelo = CollectionModel.of(accounts);
        modelo.add(linkTo(methodOn(AccountController.class).listarCuentas()).withSelfRel());

        return  new ResponseEntity<>(accounts, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public  ResponseEntity<Account> listarCuenta(@PathVariable Integer id){
        try{
            Account account = accountService.get(id);
            account.add(linkTo(methodOn(AccountController.class).listarCuenta(account.getId())).withSelfRel());
            account.add(linkTo(methodOn(AccountController.class).depositarDinero(account.getId(), null)).withRel("depositos"));
            account.add(linkTo(methodOn(AccountController.class).listarCuentas()).withRel(IanaLinkRelations.COLLECTION));

            return  new ResponseEntity<>(account, HttpStatus.OK);
        } catch (Exception exception){
            return  ResponseEntity.notFound().build();
        }
    }


    @PostMapping
    public  ResponseEntity<Account> guardarCuenta(@RequestBody Account account){
        Account account1 = accountService.save(account);

        account.add(linkTo(methodOn(AccountController.class).listarCuenta(account.getId())).withSelfRel());
        account.add(linkTo(methodOn(AccountController.class).depositarDinero(account.getId(), null)).withRel("depositos"));
        account.add(linkTo(methodOn(AccountController.class).listarCuentas()).withRel(IanaLinkRelations.COLLECTION));

        return  new ResponseEntity<>(account, HttpStatus.CREATED);
    }



    @PatchMapping("/{id}/desposito")
    public  ResponseEntity<Account> depositarDinero(@PathVariable Integer id, @RequestBody Amount amount){
        Account accountD = accountService.depositar(amount.getMonto(), id);

        accountD.add(linkTo(methodOn(AccountController.class).listarCuenta(accountD.getId())).withSelfRel());
        accountD.add(linkTo(methodOn(AccountController.class).depositarDinero(accountD.getId(), null)).withRel("depositos"));
        accountD.add(linkTo(methodOn(AccountController.class).retirarDinero(accountD.getId(), null)).withRel("retiros"));
        accountD.add(linkTo(methodOn(AccountController.class).listarCuentas()).withRel(IanaLinkRelations.COLLECTION));

        return  new ResponseEntity<>(accountD,HttpStatus.OK);
    }

    @PatchMapping("/{id}/retiro")
    public  ResponseEntity<Account> retirarDinero(@PathVariable Integer id, @RequestBody Amount amount){
        Account accountD = accountService.retirar(amount.getMonto(), id);

        accountD.add(linkTo(methodOn(AccountController.class).listarCuenta(accountD.getId())).withSelfRel());
        accountD.add(linkTo(methodOn(AccountController.class).depositarDinero(accountD.getId(), null)).withRel("depositos"));
        accountD.add(linkTo(methodOn(AccountController.class).retirarDinero(accountD.getId(), null)).withRel("retiros"));
        accountD.add(linkTo(methodOn(AccountController.class).listarCuentas()).withRel(IanaLinkRelations.COLLECTION));

        return  new ResponseEntity<>(accountD,HttpStatus.OK);
    }



    @DeleteMapping("/{id}")
    public  ResponseEntity<?> eliminarCuenta(@PathVariable Integer id){
        try{
            accountService.delete(id);
            return ResponseEntity.noContent().build();
        }catch (Exception exception){
            return  ResponseEntity.notFound().build();
        }
    }

}
