package com.autoservice.repository;

import com.autoservice.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    List<Client> findByActiveTrue();
    Optional<Client> findByEmail(String email);
}
