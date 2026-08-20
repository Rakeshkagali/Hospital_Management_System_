package com.hms.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

	@ModelAttribute("loggedInUsername")
	public String loggedInUsername(Authentication authentication) {
		return isAuthenticated(authentication) ? authentication.getName() : "";
	}

	@ModelAttribute("loggedInRole")
	public String loggedInRole(Authentication authentication) {
		if (!isAuthenticated(authentication)) {
			return "";
		}
		return authentication.getAuthorities().stream()
				.map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
				.findFirst()
				.orElse("");
	}

	private boolean isAuthenticated(Authentication authentication) {
		return authentication != null
				&& authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken);
	}
}
