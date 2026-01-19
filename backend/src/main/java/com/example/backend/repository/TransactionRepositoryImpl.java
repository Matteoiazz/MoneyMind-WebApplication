package com.example.backend.repository;

import com.example.backend.entity.Transaction;
import com.example.backend.entity.TransactionType;
import com.example.backend.entity.User;
import com.example.backend.entity.Wallet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class TransactionRepositoryImpl implements TransactionRepository {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  // MAPPER: SQL -> Oggetto Java
  private final RowMapper<Transaction> transactionMapper = (rs, rowNum) -> {
    Transaction t = new Transaction();
    t.setId(rs.getLong("id"));
    t.setDescription(rs.getString("description"));
    t.setCategory(rs.getString("category"));
    t.setAmount(rs.getBigDecimal("amount"));

    if (rs.getDate("date") != null) {
      t.setDate(rs.getDate("date").toLocalDate());
    }

    // Conversione String -> Enum
    try {
      t.setType(TransactionType.valueOf(rs.getString("type")));
    } catch (Exception e) {
      t.setType(null); // O un valore di default
    }

    // Ricostruzione "leggera" delle relazioni (solo ID)
    User u = new User();
    u.setId(rs.getLong("user_id"));
    t.setUser(u);

    Wallet w = new Wallet();
    w.setId(rs.getLong("wallet_id"));
    t.setWallet(w);

    return t;
  };

  @Override
  public Transaction save(Transaction t) {
    if (t.getId() == null) {
      return insert(t);
    } else {
      return update(t);
    }
  }

  private Transaction insert(Transaction t) {
    String sql = "INSERT INTO transactions (description, category, amount, date, type, user_id, wallet_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(con -> {
      PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
      ps.setString(1, t.getDescription());
      ps.setString(2, t.getCategory());
      ps.setBigDecimal(3, t.getAmount());
      ps.setObject(4, t.getDate());
      ps.setString(5, t.getType().name()); // Enum to String
      ps.setLong(6, t.getUser().getId());
      ps.setLong(7, t.getWallet().getId());
      return ps;
    }, keyHolder);

    if (keyHolder.getKey() != null) {
      t.setId(keyHolder.getKey().longValue());
    }
    return t;
  }

  private Transaction update(Transaction t) {
    String sql = "UPDATE transactions SET description=?, category=?, amount=?, date=?, type=?, user_id=?, wallet_id=? WHERE id=?";
    jdbcTemplate.update(sql,
      t.getDescription(), t.getCategory(), t.getAmount(), t.getDate(), t.getType().name(),
      t.getUser().getId(), t.getWallet().getId(), t.getId());
    return t;
  }

  @Override
  public Optional<Transaction> findById(Long id) {
    try {
      Transaction t = jdbcTemplate.queryForObject("SELECT * FROM transactions WHERE id=?", transactionMapper, id);
      return Optional.ofNullable(t);
    } catch (Exception e) {
      return Optional.empty();
    }
  }

  @Override
  public void deleteById(Long id) {
    jdbcTemplate.update("DELETE FROM transactions WHERE id=?", id);
  }

  @Override
  public List<Transaction> findByWalletId(Long walletId) {
    return jdbcTemplate.query("SELECT * FROM transactions WHERE wallet_id=?", transactionMapper, walletId);
  }

  @Override
  public List<Transaction> findByUserId(Long userId) {
    return jdbcTemplate.query("SELECT * FROM transactions WHERE user_id=?", transactionMapper, userId);
  }

  @Override
  public List<Transaction> findByUserIdOrderByDateDesc(Long userId, int limit) {
    String sql = "SELECT * FROM transactions WHERE user_id=? ORDER BY date DESC LIMIT ?";
    return jdbcTemplate.query(sql, transactionMapper, userId, limit);
  }

  @Override
  public void deleteByWalletId(Long walletId) {
    jdbcTemplate.update("DELETE FROM transactions WHERE wallet_id=?", walletId);
  }
}
