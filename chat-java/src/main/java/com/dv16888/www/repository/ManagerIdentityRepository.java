package com.dv16888.www.repository;

import java.util.Optional;

import com.dv16888.www.entity.Welcome;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.entity.ManagerIdentity;

public interface ManagerIdentityRepository extends JpaRepository<ManagerIdentity, Integer>{


	public Optional<ManagerIdentity> findFirstByChannel(String channel);
}
