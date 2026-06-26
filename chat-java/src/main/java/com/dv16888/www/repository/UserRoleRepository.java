package com.dv16888.www.repository;

import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;

public interface UserRoleRepository extends JpaRepository<UserRole, Integer> {
    UserRole findFirstByUser(Customerservice customerservice);

    @Modifying
    @Transactional
    @Query(nativeQuery = true, value = "delete from chat_user_role where id = :id")
    void deleteUserRoleById(int id);
}
