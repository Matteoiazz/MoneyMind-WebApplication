package com.example.backend.repository;

import com.example.backend.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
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
public class UserRepositoryImpl implements UserRepository {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
    User user = new User();
    user.setId(rs.getLong("id"));
    user.setUsername(rs.getString("username"));
    user.setEmail(rs.getString("email"));
    user.setPassword(rs.getString("password"));
    user.setResetToken(rs.getString("reset_token"));

    user.setNome(rs.getString("nome"));
    user.setCognome(rs.getString("cognome"));
    user.setSesso(rs.getString("sesso"));
    user.setTelefono(rs.getString("telefono"));
    user.setIndirizzo(rs.getString("indirizzo"));

    Date sqlDate = rs.getDate("data_di_nascita");
    if (sqlDate != null) {
      user.setDataDiNascita(sqlDate.toLocalDate());
    }

    user.setLanguage(rs.getString("language"));
    user.setCurrency(rs.getString("currency"));
    user.setPrivacyMode(rs.getBoolean("privacy_mode"));
    user.setBudgetAlerts(rs.getBoolean("budget_alerts"));

    return user;
  };

  @Override
  public User save(User user) {
    if (user.getId() == null) {
      return insert(user);
    } else {
      return update(user);
    }
  }

  private User insert(User user) {
    String sql = "INSERT INTO users (username, email, password, reset_token, nome, cognome, sesso, data_di_nascita, telefono, indirizzo, language, currency, privacy_mode, budget_alerts) " +
      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(connection -> {
      PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
      ps.setString(1, user.getUsername());
      ps.setString(2, user.getEmail());
      ps.setString(3, user.getPassword());
      ps.setString(4, user.getResetToken());
      ps.setString(5, user.getNome());
      ps.setString(6, user.getCognome());
      ps.setString(7, user.getSesso());
      ps.setObject(8, user.getDataDiNascita());
      ps.setString(9, user.getTelefono());
      ps.setString(10, user.getIndirizzo());
      ps.setString(11, user.getLanguage());
      ps.setString(12, user.getCurrency());
      ps.setBoolean(13, user.isPrivacyMode());
      ps.setBoolean(14, user.isBudgetAlerts());
      return ps;
    }, keyHolder);

    if (keyHolder.getKey() != null) {
      user.setId(keyHolder.getKey().longValue());
    }
    return user;
  }

  private User update(User user) {
    String sql = "UPDATE users SET username=?, email=?, password=?, reset_token=?, nome=?, cognome=?, sesso=?, data_di_nascita=?, " +
      "telefono=?, indirizzo=?, language=?, currency=?, privacy_mode=?, budget_alerts=? WHERE id=?";

    jdbcTemplate.update(sql,
      user.getUsername(), user.getEmail(), user.getPassword(), user.getResetToken(),
      user.getNome(), user.getCognome(), user.getSesso(), user.getDataDiNascita(),
      user.getTelefono(), user.getIndirizzo(),
      user.getLanguage(), user.getCurrency(), user.isPrivacyMode(), user.isBudgetAlerts(),
      user.getId());

    return user;
  }

  @Override
  public Optional<User> findById(Long id) {
    String sql = "SELECT * FROM users WHERE id = ?";
    try {
      User user = jdbcTemplate.queryForObject(sql, userRowMapper, id);
      return Optional.ofNullable(user);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public Optional<User> findByEmail(String email) {
    String sql = "SELECT * FROM users WHERE email = ?";
    try {
      User user = jdbcTemplate.queryForObject(sql, userRowMapper, email);
      return Optional.ofNullable(user);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public Optional<User> findByUsername(String username) {
    String sql = "SELECT * FROM users WHERE username = ?";
    try {
      User user = jdbcTemplate.queryForObject(sql, userRowMapper, username);
      return Optional.ofNullable(user);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public Optional<User> findByResetToken(String resetToken) {
    String sql = "SELECT * FROM users WHERE reset_token = ?";
    try {
      User user = jdbcTemplate.queryForObject(sql, userRowMapper, resetToken);
      return Optional.ofNullable(user);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public boolean existsByEmail(String email) {
    String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
    Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
    return count != null && count > 0;
  }

  @Override
  public boolean existsByUsername(String username) {
    String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
    Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
    return count != null && count > 0;
  }

  @Override
  public List<User> findAll() {
    String sql = "SELECT * FROM users";
    return jdbcTemplate.query(sql, userRowMapper);
  }

  @Override
  public void deleteById(Long id) {
    String sql = "DELETE FROM users WHERE id = ?";
    jdbcTemplate.update(sql, id);
  }

  @Override
  public void addRelationUserWallet(Long userId, Long walletId) {
    String sql = "INSERT INTO user_wallets (user_id, wallet_id) VALUES (?, ?)";
    jdbcTemplate.update(sql, userId, walletId);
  }
}
