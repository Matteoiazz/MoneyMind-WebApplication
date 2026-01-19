package com.example.backend.repository;

import com.example.backend.entity.Transaction;
import com.example.backend.entity.Wallet;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

  Transaction save(Transaction transaction);

  Optional<Transaction> findById(Long id);

  void deleteById(Long id);

  List<Transaction> findByWalletId(Long walletId);

  List<Transaction> findByUserId(Long userId);

  List<Transaction> findByUserIdOrderByDateDesc(Long userId, int limit);

  void deleteByWalletId(Long walletId);
}
