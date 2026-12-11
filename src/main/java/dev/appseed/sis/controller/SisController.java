package dev.appseed.sis.controller;


import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.appseed.sis.dto.AccessTokenListDto;
import dev.appseed.sis.dto.NotificationPayload;
import dev.appseed.sis.security.SentinelPrincipal;
import dev.appseed.sis.service.SetupService;
import dev.appseed.sis.service.SisService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/sis/v1")
public class SisController {
	private final SetupService setupService;
	private final SisService sisService;
	
	public SisController(SetupService setupService,
			SisService sisService
			) {
		this.setupService = setupService;
		this.sisService = sisService;
	}
	
	@PostMapping("/callbacks/sentinel")
    public ResponseEntity<Void> test(
            @AuthenticationPrincipal SentinelPrincipal principal,
            @Valid @RequestBody NotificationPayload payload
    ) {
		
		System.out.println(payload);
		
		sisService.saveSentinelResponse(payload);
		
    	return ResponseEntity.ok().build();
    }
	
	@PostMapping("/callbacks/sentinel/claim-pending")
    public ResponseEntity<Void> claimPending(
            @AuthenticationPrincipal SentinelPrincipal principal
    ) {
		this.sisService.claimPendingRequest();
		
    	return ResponseEntity.ok().build();
    }
	

	@PostMapping("/credentials")
    public ResponseEntity<AccessTokenListDto> generateKeyPair(
            @AuthenticationPrincipal SentinelPrincipal principal
    ) {
    	return ResponseEntity.ok(this.setupService.generateKeyPair());
    }
}
