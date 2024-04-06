package com.code;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@OpenAPIDefinition(info=@Info(title = "Stock Market analysis API's", version = "V1",description = "Basic OHLC Data analysis"))
public class MarketanalysisApplication {

	public static void main(String[] args) {
		SpringApplication.run(MarketanalysisApplication.class, args);
	}

}
