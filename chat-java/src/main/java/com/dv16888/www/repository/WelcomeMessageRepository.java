package com.dv16888.www.repository;

import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Welcome;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WelcomeMessageRepository extends JpaRepository<Welcome, Integer> {

    Optional<Welcome> findFirstByManagerIdentity(ManagerIdentity managerIdentity);
}
