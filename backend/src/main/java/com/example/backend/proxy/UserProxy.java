package com.example.backend.proxy;

import com.example.backend.entity.Transaction;
import com.example.backend.entity.User;
import com.example.backend.entity.Wallet;
import com.example.backend.repository.TransactionRepository;
import com.example.backend.repository.WalletRepository;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserProxy extends User {

  @JsonIgnore
  private TransactionRepository transactionRepository;

  @JsonIgnore
  private WalletRepository walletRepository;

  public UserProxy(User userBase, TransactionRepository transRepo, WalletRepository walletRepo) {
    super();

    // Copia dati base
    this.setId(userBase.getId());
    this.setNome(userBase.getNome());
    this.setCognome(userBase.getCognome());
    this.setEmail(userBase.getEmail());
    this.setUsername(userBase.getUsername());
    this.setPassword(userBase.getPassword());
    this.setResetToken(userBase.getResetToken());

    this.setSesso(userBase.getSesso());
    this.setDataDiNascita(userBase.getDataDiNascita());
    this.setTelefono(userBase.getTelefono());
    this.setIndirizzo(userBase.getIndirizzo());

    this.setLanguage(userBase.getLanguage());
    this.setCurrency(userBase.getCurrency());
    this.setPrivacyMode(userBase.isPrivacyMode());
    this.setBudgetAlerts(userBase.isBudgetAlerts());

    // Inizializza i repository
    this.transactionRepository = transRepo;
    this.walletRepository = walletRepo;

    // Forza le liste a NULL per attivare il Lazy Loading
    super.setTransactions(null);
    super.setWallets(null);
  }

  @Override
  public List<Transaction> getTransactions() {
    if (super.getTransactions() == null) {
      List<Transaction> realTransactions = transactionRepository.findByUserId(this.getId());
      super.setTransactions(realTransactions);
    }
    return super.getTransactions();
  }

  @Override
  public Set<Wallet> getWallets() {
    if (super.getWallets() == null) {
      List<Wallet> walletList = walletRepository.findAllByMembers_Id(this.getId());
      super.setWallets(new HashSet<>(walletList));
    }
    return super.getWallets();
  }
}
