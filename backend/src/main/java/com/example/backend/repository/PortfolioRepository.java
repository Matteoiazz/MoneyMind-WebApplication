package com.example.backend.repository;

import com.example.backend.entity.Portfolio;
import java.util.Optional;

public interface PortfolioRepository {
  Portfolio save(Portfolio portfolio);
  Optional<Portfolio> findById(Long id);

  Optional<Portfolio> findByUserId(Long userId);

  void deleteById(Long id);
}
