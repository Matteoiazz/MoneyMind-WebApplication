package com.example.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "wallets")
public class Wallet {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  @Column(name = "max_transfer_limit")
  private BigDecimal maxTransferLimit;

  @Column(unique = true, length = 6)
  private String inviteCode;

  private boolean personal = false;

  // --- FUNZIONI ADMIN ---
  @ManyToOne
  @JoinColumn(name = "admin_id")
  @JsonIgnoreProperties({"wallets", "password", "email", "transactions"}) // Ignora per evitare loop JSON
  private User admin;

  private BigDecimal monthlyBudget;

  private boolean active = true;

  // --- RELAZIONI ---
  @ManyToMany(mappedBy = "wallets")
  @JsonIgnoreProperties("wallets")
  private Set<User> members = new HashSet<>();

  public void addMember(User user) {
    this.members.add(user);
    user.getWallets().add(this);
  }
}
