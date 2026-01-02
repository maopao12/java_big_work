package com.example.javabigwork.entity.client;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Integer> {


    @Query(value = "select c from Client c where c.name like :findCondition")
    Page<Client> findByCondition(String findCondition, Pageable pageable);

    public Client findByName(String name);
}
