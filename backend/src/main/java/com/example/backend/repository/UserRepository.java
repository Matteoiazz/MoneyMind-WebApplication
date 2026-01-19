package com.example.backend.repository;

import com.example.backend.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {

  User save(User user);
  Optional<User> findById(Long id);
  List<User> findAll();
  void deleteById(Long id);

  Optional<User> findByEmail(String email);
  Optional<User> findByUsername(String username);
  Optional<User> findByResetToken(String resetToken);

  boolean existsByEmail(String email);
  boolean existsByUsername(String username);

  void addRelationUserWallet(Long userId, Long walletId);
}
