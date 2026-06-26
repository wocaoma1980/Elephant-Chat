package com.dv16888.www.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;

public interface LoginDeviceRepository extends JpaRepository<LoginDevice, String>{
	List<LoginDevice> findAllByCustomerserviceAndActivate(Customerservice c, Boolean activate);
	Optional<LoginDevice> findFirstByCustomerserviceAndActivate(Customerservice c, Boolean activate);
	
	 @Modifying
	 @Query("UPDATE LoginDevice ld SET ld.activate = false WHERE ld.deviceuuid = :deviceuuid")
	 int deactivateDevice(@Param("deviceuuid") String deviceuuid);
	 
	 @Modifying
	 @Query("UPDATE LoginDevice ld SET ld.activate = false WHERE ld.customerservice = :customerservice")
	 int deactivateAllByCustomerService(@Param("customerservice") Customerservice customerservice);
}
