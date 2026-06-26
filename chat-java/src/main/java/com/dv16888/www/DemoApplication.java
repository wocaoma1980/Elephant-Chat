package com.dv16888.www;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import com.dv16888.www.config.RocketConfig;
import com.dv16888.www.service.Ip2LocationsService;
import com.dv16888.www.vo.Ip2location;

import io.github.centrifugal.centrifuge.Client;

import javax.annotation.PostConstruct;
import java.util.Locale;
import java.util.TimeZone;

@SpringBootApplication
@RestController
public class DemoApplication implements WebMvcConfigurer {
	static Logger logger = LogManager.getLogger(DemoApplication.class);
	
	@Autowired
	private ChatMessageSubscriber chatMessageSubscriber;
	@Autowired
	private RocketMQSubscriber mqSubscriber;
	@Autowired
	private Client client;
	   @Autowired
	    private Ip2LocationsService ip2LocationsService;
	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Yangon"));
		SpringApplication.run(DemoApplication.class, args);
		
	}
	
	@Bean
	public CommandLineRunner commandLineRunner(String... args) {
		
		return new CommandLineRunner() {
//			RocketMQSubscriber mqSubscriber = beanFactory.getBean(RocketMQSubscriber.class);
			@Override
			public void run(String... args) throws Exception {
				// TODO Auto-generated method stub
//				Thread.sleep(10L);
				mqSubscriber.SubscribeTopics(RocketConfig.CONSUMER, RocketConfig.NAME_SERVER, RocketConfig.TAGS);
				logger.info(RocketConfig.NAME_SERVER);
				chatMessageSubscriber.SubscribeTopic(RocketConfig.CONSUMER2, RocketConfig.NAME_SERVER, RocketConfig.TAGS2);
//				client.connect();
//				Long decimal_ip = 1733390593L;
//		        logger.info(decimal_ip);
//
//		        Ip2location ip2 = ip2LocationsService.getLocation(decimal_ip);
			}

		};

	}


	@Bean
	public LocaleResolver localeResolver() {
		CookieLocaleResolver localeResolver = new CookieLocaleResolver();
		localeResolver.setDefaultLocale(Locale.SIMPLIFIED_CHINESE);

		return localeResolver;
	}

	@Bean
	public LocaleChangeInterceptor localeChangeInterceptor() {
		LocaleChangeInterceptor localeChangeInterceptor = new LocaleChangeInterceptor();
		// Defaults to "locale" if not set
		localeChangeInterceptor.setParamName("localeData");
		return localeChangeInterceptor;
	}

	@Override
	public void addInterceptors(InterceptorRegistry interceptorRegistry) {
		interceptorRegistry.addInterceptor(localeChangeInterceptor());
	}

	// Bean added to test pluralization functionalities of spring-icu dependency
//	@Bean
//	public ICUMessageSource messageSource() {
//		ICUReloadableResourceBundleMessageSource messageSource = new ICUReloadableResourceBundleMessageSource();
//		messageSource.setBasename("classpath:lang/res");
//		messageSource.setDefaultEncoding("UTF-8");
//		return messageSource;
//	}

	@PostConstruct
	void setDefaultTimezone()  {
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Yangon"));
	}

}