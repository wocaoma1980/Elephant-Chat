package com.dv16888.www.model;

import com.dv16888.www.entity.Customerservice;
import com.dv16888.www.entity.LoginDevice;
import com.dv16888.www.entity.ManagerIdentity;
import com.dv16888.www.entity.Roles;

import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
@Data
@NoArgsConstructor
public class CustomUserDetails implements UserDetails {

	private Customerservice user;
	private LoginDevice device;
	private ManagerIdentity identity;
	public CustomUserDetails(LoginDevice device) {
//		this.identity = identity;
		this.device = device;
		user = device.getCustomerservice();
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		Set<Roles> roles = user.getRolesSet();
		List<SimpleGrantedAuthority> authorities = new ArrayList<>();
		for (Roles role : roles){
			authorities.add(new SimpleGrantedAuthority(role.getName()));
		}
		return authorities;
	}

	@Override
	public String getPassword() {
		return user.getPassword();
	}

	@Override
	public String getUsername() {
		return user.getUsername();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

	public int getId(){
		return user.getCsid();
	}

	public Customerservice getCustomerService(){
		return user;
	}

	public Roles getRoleOfUser(){
		Set<Roles> roles = user.getRolesSet();
		List<Roles> rolesList = new ArrayList<>(roles);
		return rolesList.get(0);
	}
	public ManagerIdentity getIdentity() {
		return user.getIdentity();
	}

}
