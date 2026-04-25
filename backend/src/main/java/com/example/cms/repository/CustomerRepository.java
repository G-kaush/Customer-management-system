package com.example.cms.repository;

import com.example.cms.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByNicNumber(String nicNumber);

    boolean existsByNicNumberAndIdNot(String nicNumber, Long id);

    List<Customer> findByNicNumberIn(Collection<String> nicNumbers);

    @Query("select c from Customer c where " +
            "(:search is null or lower(c.name) like lower(concat('%', :search, '%')) " +
            "or lower(c.nicNumber) like lower(concat('%', :search, '%')))")
    Page<Customer> search(@Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths = {"addresses", "addresses.city", "addresses.country", "familyMembers"})
    @Query("select c from Customer c where c.id = :id")
    Optional<Customer> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"addresses", "addresses.city", "addresses.country", "familyMembers"})
    List<Customer> findByNicNumberInOrderByIdAsc(Collection<String> nicNumbers);
}
