package org.nvictor.vkgroup.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

	@Value("${vk.base-url}")
	private String vkBaseUrl;

	@Bean
	public WebClient webClient() {
		return WebClient.builder()
				.baseUrl(vkBaseUrl)
				.build();
	}
}
