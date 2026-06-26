
package com.dv16888.www.config;

import com.dv16888.www.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.SecurityContextPersistenceFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.web.session.SessionManagementFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;


@Configuration
@EnableWebSecurity
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {
	@Autowired
	private LogoutSuccessHandler logoutSuccessHandler;
	

	@Autowired
	private LoginSuccessHandler loginSuccessHandler;
	
	@Autowired
	
	private DaoExtendProvider daoExtendProvider;
	
	
//	@Autowired
//	private UserDetailsService detailsService;
	
//	@Bean
//	public BCryptPasswordEncoder passwordEncoder() {
//		return new BCryptPasswordEncoder();
//	}
//	@Bean
//	public DaoExtendProvider daoExtendProvider() {
//		DaoExtendProvider daoExtendProvider = new DaoExtendProvider();
//	}
	@Bean
	public AuthenticationManager authenticationManager() {
	      
//	        return new ProviderManager(authenticationProvider());
		return new ProviderManager(daoExtendProvider);
	    }
//	@Bean
//	public DaoAuthenticationProvider authenticationProvider() {
////		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
//		daoExtendProvider.setUserDetailsService(userDetailsService());
//		daoExtendProvider.setPasswordEncoder(passwordEncoder());
//		
//		return daoExtendProvider;
//	}

	@Override

	protected void configure(AuthenticationManagerBuilder auth) throws Exception {
//		daoExtendProvider.setUserDetailsService(userDetailsService());
		auth.authenticationProvider(daoExtendProvider);
	}

	@Bean
	@DependsOn(value = "authenticationManager")
	public CustomUsernamePasswordAuthenticationFilter authenticationFilter() {
		return new CustomUsernamePasswordAuthenticationFilter(authenticationManager());
	}
	@Autowired
	public ParameterFilter parameterFilter;
	
	@Autowired
	public TestCorsFilter testCorsFilter;
	
	@Autowired
	public AfterCorsFilter afterCorsFilter;
	
//	@Autowired
//	public FilterBeforeAllFilter filterBeforeAllFilter;
//	"/quickreply/**",
	@Override
	protected void configure(HttpSecurity http) throws Exception {

//		http.cors().and().csrf().disable();
//		.addFilterBefore(filterBeforeAllFilter, SecurityContextPersistenceFilter.class)
        http.addFilterBefore(testCorsFilter, CorsFilter.class).addFilterAfter(afterCorsFilter, CorsFilter.class).addFilterBefore(parameterFilter, SessionManagementFilter.class).addFilterAt(authenticationFilter(), UsernamePasswordAuthenticationFilter.class).authorizeRequests(requests -> requests
                .antMatchers("/backend", "/records")
                .hasAnyAuthority("总客服后台", "客服")
                .antMatchers("/quickreply_view/**", "/user/**", "/questions/**", "/system-title",
                        "/notebook-list", "/notebook-delete/**", "/notebook-view/**", "/customers", "/manager/**")
                .hasAnyAuthority("总客服后台")
                .anyRequest()
//			.authenticated()
                .permitAll())
        		
                .cors().and().csrf(c -> c.disable())

                .formLogin(login -> login
//                        .loginPage("/login")
                        .usernameParameter("username")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                        .successHandler(loginSuccessHandler))
                .logout(logout -> logout
                        .logoutSuccessHandler(logoutSuccessHandler)
                        .logoutSuccessUrl("/")
                        .permitAll())

                .exceptionHandling().accessDeniedPage("/403").and()
               
                .sessionManagement()
                .maximumSessions(1);
                
        		
	}

	@Bean(name = "corsconfig")
	CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
//		configuration.setAllowedOriginPatterns(Arrays.asList("*"));
		configuration.setAllowedOrigins(Arrays.asList("http://localhost", "capacitor://localhost", "https://customerservice.hualong.xyz", "http://43.156.111.253"));
//		configuration.setAllowedOrigins(Arrays.asList("*"));
		//		configuration.setAllowedMethods(Arrays.asList("*"));
		configuration.setAllowedHeaders(Arrays.asList("*"));
//		configuration.setAllowCredentials(true);
		List<String> allowedOriginPatterns = new ArrayList<>();
		allowedOriginPatterns.add("*://*");
		allowedOriginPatterns.add(CorsConfiguration.ALL);
		configuration.setAllowedOriginPatterns(allowedOriginPatterns);
		
		configuration.addAllowedHeader(CorsConfiguration.ALL);
		configuration.addAllowedMethod(CorsConfiguration.ALL);
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		
		return source;
		
	}

	@Bean
	public SessionRegistry sessionRegistry() {
		return new SessionRegistryImpl();
	}
	@Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

}

