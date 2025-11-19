package com.eamrfid.tagcontrol.tcidp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class TcidpApplication {

	public static void main(String[] args) {
		SpringApplication.run(TcidpApplication.class, args);
	}

}