package com.example.biblioteca_api.repository;

import com.example.biblioteca_api.model.Leitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LeitorRepository extends JpaRepository<Leitor, Long>, JpaSpecificationExecutor<Leitor> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
