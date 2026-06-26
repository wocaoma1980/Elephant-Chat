package com.dv16888.www.config;

import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.model.CustomUserDetails;
import com.dv16888.www.repository.LoginDeviceRepository;
import com.dv16888.www.service.CustomerServiceService;
import com.dv16888.www.service.SocketService;

import io.github.centrifugal.centrifuge.Client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Component
public class LogoutSuccessHandler extends SimpleUrlLogoutSuccessHandler {

    @Autowired
    private CustomerServiceService customerService;
    @Autowired
    private LoginDeviceRepository deviceRepository;
    @Autowired
    private SocketService socketService;
    @Override
    public void onLogoutSuccess(HttpServletRequest request,
                                HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
    	logger.info("logout logout logout logout");
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // Update Customer Service
        Customerservice customerservice = userDetails.getCustomerService();
//        customerservice.setActive((byte)0);
        customerService.save(customerservice);

        // Remove user from session registry
        customerService.removeUserSession(authentication.getPrincipal());
        LoginDevice d = userDetails.getDevice();
        d.setActivate(false);
        deviceRepository.save(d);
        List<LoginDevice> alldevices = deviceRepository.findAllByCustomerserviceAndActivate(customerservice, true);
        if(alldevices == null) {
        	customerservice.setActive((byte)0);
            customerService.save(customerservice);
            String jointConnection = String.valueOf(userDetails.getId());
            Client client =  socketService.getSocketClient(jointConnection);
            client.disconnect();
        }
        	
        
        super.onLogoutSuccess(request, response, authentication);
    }
}