package com.dv16888.www.service;

import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.UserRole;
import com.dv16888.www.exception.UserNotFoundException;
import com.dv16888.www.repository.CustomerServiceRepository;
import com.dv16888.www.repository.ManagerIdentityRepository;
import com.dv16888.www.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerServiceService {

    @Autowired
    private CustomerServiceRepository repository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    @Qualifier("sessionRegistry")
    private SessionRegistry sessionRegistry;
    
    @Autowired
    private ManagerIdentityRepository identityRepository;

    public List<Customerservice> listAll(){
        return repository.findAll();
    }

   public List<Customerservice> getAllActiveCustomer(Byte active){
        return repository.findByActive(active);
   }
   public List<Customerservice> getAllActiveCustomerByIdentity(Byte active, ManagerIdentity identity){
       return repository.findByActiveAndIdentity(active, identity);
  }
   public void save(Customerservice chatCustomerService) {
        repository.save(chatCustomerService);
   }
   public List<Customerservice> getAll(){
        List<Customerservice> result = (List<Customerservice>) repository.findAll();
        if (result.size() > 0){
            return result;
        } else {
            return new ArrayList<Customerservice>();
        }
   }
   public List<Customerservice> getAllCs(String channel){
	   ManagerIdentity identity = identityRepository.findFirstByChannel(channel).orElse(null);
	   List<Customerservice> result = repository.findByIdentity(identity).orElse(new ArrayList<>());
	   return result;
   }
   public Customerservice getById(Integer csid) throws UserNotFoundException {
       Optional<Customerservice> user = repository.findById(csid);
       if (user.isPresent()){
           return user.get();
       } else {
           throw new UserNotFoundException("CustomerService id not found-  " + csid);
       }
   }

   public Customerservice createOrUpdate(Customerservice user, String channel){
	   ManagerIdentity identity = identityRepository.findFirstByChannel(channel).orElse(null);
        if (user.getCsid() == null){
        	user.setIdentity(identity);
            user = repository.save(user);
            return user;
        } else {
            Optional<Customerservice> customerservice = repository.findById(user.getCsid());
            if (customerservice.isPresent()){
                Customerservice newUser = customerservice.get();
                newUser.setUsername(user.getUsername());
                newUser.setPassword(user.getPassword());
                newUser.setActive(user.getActive());
//                newUser.setSalt(user.getSalt());
                newUser.setRealname(user.getRealname());
                newUser = repository.save(newUser);
                return newUser;
            } else {
                user = repository.save(user);
                return user;
            }
        }
   }
   public void deleteById(Integer csid) {
        Customerservice user = repository.findFirstByCsid(csid);
        System.out.println("asdfasdf "+ user.getUsername());
       UserRole userRole = userRoleRepository.findFirstByUser(user);
       if(userRole != null) userRoleRepository.deleteUserRoleById(userRole.getId());
        if (user != null){
            System.out.println("delete ");
            repository.deleteUserById(csid);
        }
   }

   public int countOfActiveCustomer(byte active){
        return repository.countByActive(active);
   }

   public int countAllLoginList(){
       List<Object> principals = sessionRegistry.getAllPrincipals();

       return principals.size();
   }

   public void removeUserSession(Object princi){
       List<Object> principals = sessionRegistry.getAllPrincipals();
       for (Object principal : principals) {
           List<SessionInformation> sessions = sessionRegistry.getAllSessions(principal, true);
           for (SessionInformation sessionInfo : sessions) {
               if (princi.equals(sessionInfo.getPrincipal())) {
                   if (!sessionInfo.isExpired()) sessionInfo.expireNow();
                   sessionRegistry.removeSessionInformation(sessionInfo.getSessionId());
               }
           }
       }
   }

//   public List<Customerservice> getAllLoginUser(){
//       List<Object> principals = sessionRegistry.getAllPrincipals();
//
//       List<Customerservice> customerList = new ArrayList<Customerservice>();
//
//       for (Object principal: principals) {
//           if (principal instanceof Customerservice) {
//               customerList.add((Customerservice) principal);
//           }
//       }
//       return customerList;
//   }
}
