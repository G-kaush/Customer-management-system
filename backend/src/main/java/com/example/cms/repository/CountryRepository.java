package com.example.cms.repository;

import com.example.cms.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CountryRepository extends JpaRepository<Country, Long> {

    Optional<Country> findByNameIgnoreCase(String name);

    @Query("select c from Country c where lower(c.name) in :normalizedNames")
    List<Country> findAllByNormalizedNames(@Param("normalizedNames") Set<String> normalizedNames);
}
