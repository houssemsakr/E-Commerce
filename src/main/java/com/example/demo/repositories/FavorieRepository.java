package com.example.demo.repositories;
import com.example.demo.models.Favorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FavorieRepository extends JpaRepository<Favorie, Long> {
    @Query("SELECT f FROM Favorie f WHERE f.client.id = :clientId")
    List<Favorie> findFavorieByClientIdJPQL(@Param("clientId") Long clientId);

}