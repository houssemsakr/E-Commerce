package com.example.demo.repositories;

import com.example.demo.models._Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TokenRepository extends JpaRepository<_Token,Long> {
    @Query("select t from _Token t where t.user.email = ?1")
    _Token findByUserEmail(String email);
}
