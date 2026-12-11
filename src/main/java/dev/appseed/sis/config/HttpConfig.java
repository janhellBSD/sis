package dev.appseed.sis.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpConfig {
	 @Bean
	    public RestClient restClient(
	            @Value("${heineken.http.connect-timeout}") int connectTimeout,
	            @Value("${heineken.http.read-timeout}") int readTimeout) {

	        SimpleClientHttpRequestFactory factory =
	                new SimpleClientHttpRequestFactory();

	        factory.setConnectTimeout(connectTimeout);
	        factory.setReadTimeout(readTimeout);

	        return RestClient.builder()
	                .requestFactory(factory)
	                .build();
	    }
}
