package com.example.backend.service;

import com.example.backend.entity.User;
import com.example.backend.entity.Wallet;
import com.example.backend.proxy.UserProxy;
import com.example.backend.repository.TransactionRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private WalletRepository walletRepository;

  @Autowired
  private TransactionRepository transactionRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  // --- 1. REGISTRAZIONE ---
  @Transactional
  public User registerUser(User user) {
    // A. Controllo esistenza email
    if (userRepository.findByEmail(user.getEmail()).isPresent()) {
      throw new RuntimeException("Email già registrata!");
    }

    // B. Preparazione dati utente
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    user.setResetToken(generateResetToken());

    // C. Salvataggio Utente (JDBC)
    User savedUser = userRepository.save(user);

    // D. Creazione Wallet Personale
    Wallet personalWallet = new Wallet();
    personalWallet.setName("Mio Portafoglio");
    personalWallet.setPersonal(true);
    personalWallet.setActive(true);
    personalWallet.setMonthlyBudget(BigDecimal.ZERO);

    personalWallet.setAdmin(savedUser);
    personalWallet.setInviteCode(UUID.randomUUID().toString().substring(0, 6).toUpperCase());

    // E. Salvataggio Wallet
    Wallet savedWallet = walletRepository.save(personalWallet);

    // F. Relazione Manuale (Tabella Ponte)
    userRepository.addRelationUserWallet(savedUser.getId(), savedWallet.getId());

    return savedUser;
  }

  // --- 2. LOGIN ---
  public User loginUser(String email, String password) {
    Optional<User> userOptional = userRepository.findByEmail(email);
    if (userOptional.isPresent()) {
      User user = userOptional.get();
      if (passwordEncoder.matches(password, user.getPassword())) {
        return new UserProxy(user, transactionRepository, walletRepository);
      }
    }
    return null;
  }

  // --- 3. GET USER ---
  public User getUserByIdWithProxy(Long id) {
    User user = userRepository.findById(id)
      .orElseThrow(() -> new RuntimeException("Utente non trovato"));

    if (user.getResetToken() == null || user.getResetToken().isEmpty()) {
      user.setResetToken(generateResetToken());
      userRepository.save(user);
    }

    return new UserProxy(user, transactionRepository, walletRepository);
  }

  // --- 4. RESET PASSWORD ---
  public void resetPasswordWithRecoveryCode(String email, String recoveryCode, String newPassword) {
    User user = userRepository.findByEmail(email)
      .orElseThrow(() -> new RuntimeException("Nessun utente trovato con questa email."));

    String dbToken = user.getResetToken();

    if (dbToken == null || !dbToken.equalsIgnoreCase(recoveryCode.trim())) {
      throw new RuntimeException("Il codice di recupero non è corretto.");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(user);
  }

  private String generateResetToken() {
    return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
  }
}
