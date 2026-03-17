package com.example.nids.blacklist.repository;

import com.example.nids.blacklist.entity.BlacklistIp;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BlacklistIpRepository extends JpaRepository<BlacklistIp, Long> {
    Optional<BlacklistIp> findByIp(String ip);
    long countByIpIsNotNull();
}
