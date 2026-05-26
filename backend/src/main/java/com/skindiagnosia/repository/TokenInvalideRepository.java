package com.skindiagnosia.repository;

import com.skindiagnosia.model.entity.TokenInvalide;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenInvalideRepository extends JpaRepository<TokenInvalide, Long> {

    boolean existsByToken(String token);
}
