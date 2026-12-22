package com.example.foxrescue.fox.repository;

import com.example.foxrescue.fox.domain.Fox;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoxRepository extends JpaRepository<Fox, Long> {
}
