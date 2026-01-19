package com.example.backend.repository;

import com.example.backend.entity.Portfolio;
import com.example.backend.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;

@Repository
public class PortfolioRepositoryImpl implements PortfolioRepository {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  // MAPPER: Trasforma riga DB -> Oggetto Java
  private final RowMapper<Portfolio> portfolioMapper = (rs, rowNum) -> {
    Portfolio p = new Portfolio();
    p.setId(rs.getLong("id"));
    p.setName(rs.getString("name"));
    p.setTotalInvested(rs.getDouble("total_invested"));

    User u = new User();
    u.setId(rs.getLong("user_id"));
    p.setUser(u);

    // La lista investments rimane NULL/Vuota (passa al Proxy)
    return p;
  };

  @Override
  public Portfolio save(Portfolio p) {
    if (p.getId() == null) {
      return insert(p);
    } else {
      return update(p);
    }
  }

  private Portfolio insert(Portfolio p) {
    String sql = "INSERT INTO portfolios (name, total_invested, user_id) VALUES (?, ?, ?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(con -> {
      PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
      ps.setString(1, p.getName());
      ps.setDouble(2, p.getTotalInvested());
      ps.setLong(3, p.getUser().getId());
      return ps;
    }, keyHolder);

    if (keyHolder.getKey() != null) {
      p.setId(keyHolder.getKey().longValue());
    }
    return p;
  }

  private Portfolio update(Portfolio p) {
    String sql = "UPDATE portfolios SET name=?, total_invested=?, user_id=? WHERE id=?";
    jdbcTemplate.update(sql,
      p.getName(),
      p.getTotalInvested(),
      p.getUser().getId(),
      p.getId());
    return p;
  }

  @Override
  public Optional<Portfolio> findById(Long id) {
    try {
      String sql = "SELECT * FROM portfolios WHERE id = ?";
      Portfolio p = jdbcTemplate.queryForObject(sql, portfolioMapper, id);
      return Optional.ofNullable(p);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public Optional<Portfolio> findByUserId(Long userId) {
    try {
      String sql = "SELECT * FROM portfolios WHERE user_id = ?";
      Portfolio p = jdbcTemplate.queryForObject(sql, portfolioMapper, userId);
      return Optional.ofNullable(p);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public void deleteById(Long id) {
    jdbcTemplate.update("DELETE FROM portfolios WHERE id = ?", id);
  }
}
