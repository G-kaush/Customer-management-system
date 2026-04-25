package com.example.cms.repository;

import com.example.cms.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CityRepository extends JpaRepository<City, Long> {

    Optional<City> findByNameIgnoreCase(String name);

    @Query("select c from City c where lower(c.name) in :normalizedNames")
    List<City> findAllByNormalizedNames(@Param("normalizedNames") Set<String> normalizedNames);
}
