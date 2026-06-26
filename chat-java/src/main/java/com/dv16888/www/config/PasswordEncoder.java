package com.dv16888.www.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component(value = "bcrypt")
public class PasswordEncoder extends BCryptPasswordEncoder{

}
