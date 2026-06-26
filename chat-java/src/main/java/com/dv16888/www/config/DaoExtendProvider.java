package com.dv16888.www.config;

import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import com.dv16888.www.DemoApplication;
import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.repository.CustomerServiceRepository;
import com.dv16888.www.repository.LoginDeviceRepository;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Component
@DependsOn(value = {"UserDetailsService", "bcrypt"})

//@AllArgsConstructor
@NoArgsConstructor
public class DaoExtendProvider extends DaoAuthenticationProvider{

	static Logger logger = LogManager.getLogger(DaoExtendProvider.class);
	@Autowired
	private LoginDeviceRepository deviceRepository;
	
	@Autowired
	private CustomerServiceRepository customerServiceRepository;
	
	@Autowired
	UserDetailsService detailsService;
	
	@Autowired
	PasswordEncoder encoder;
	
//	public DaoExtendProvider(UserDetailsService detailsService) {
//		
//		super();
//		logger.info("called super");
//		logger.info(detailsService.getClass());
////		this.detailsService = detailsService;
//		super.setUserDetailsService(detailsService);
//	}

	
	@Override
	protected void additionalAuthenticationChecks(UserDetails userDetails,
			UsernamePasswordAuthenticationToken authentication) throws AuthenticationException {
		
		
		// TODO Auto-generated method stub
		super.additionalAuthenticationChecks(userDetails, authentication);
//		String csuser = userDetails.getUsername();
//		Customerservice c = customerServiceRepository.findByUsername(csuser);
//		
//		LoginDevice loginDevice = deviceRepository.findFirstByCustomerserviceAndActivate(c, true).orElse(null);
		
//		if(loginDevice!=null) {
//			throw new SameLoginError("Login in another device");
//		}
//		LoginDevice device = new LoginDevice();
//	    device.setCustomerservice(c);
//	    device.setDeviceuuid(UUID.randomUUID().toString());
//	    device.setActivate(true);
//	        
//	     deviceRepository.save(device);
	     
		
		
		
	}
	@Override
	protected void doAfterPropertiesSet() {
		super.setUserDetailsService(detailsService);
		super.setPasswordEncoder(encoder);
	}
	
	@Override
	protected Authentication createSuccessAuthentication(Object principal, Authentication authentication,
			UserDetails user) {
		
		// TODO Auto-generated method stub
		return super.createSuccessAuthentication(principal, authentication, user);
	}

	class SameLoginError extends AuthenticationException{

		public SameLoginError(String msg) {
			super(msg);
			// TODO Auto-generated constructor stub
		}
		
	}
	

}
