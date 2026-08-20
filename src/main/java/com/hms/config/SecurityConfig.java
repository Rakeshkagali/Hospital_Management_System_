package com.hms.config;

import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import com.hms.service.UserService;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
		return new PasswordEncoder() {
			@Override
			public String encode(CharSequence rawPassword) {
				return bcrypt.encode(rawPassword);
			}

			@Override
			public boolean matches(CharSequence rawPassword, String encodedPassword) {
				return encodedPassword != null
						&& (encodedPassword.startsWith("$2") ? bcrypt.matches(rawPassword, encodedPassword)
								: encodedPassword.contentEquals(rawPassword));
			}

			@Override
			public boolean upgradeEncoding(String encodedPassword) {
				return encodedPassword != null && !encodedPassword.startsWith("$2");
			}
		};
	}

	@Bean
	public AuthenticationProvider authenticationProvider(UserService userService, PasswordEncoder passwordEncoder) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(userService);
		provider.setUserDetailsPasswordService(userService);
		provider.setPasswordEncoder(passwordEncoder);
		return provider;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProvider authenticationProvider)
			throws Exception {
		http
//	          .csrf(csrf -> csrf.disable())

				.authenticationProvider(authenticationProvider).authorizeHttpRequests(
						auth -> auth
								.requestMatchers("/", "/signin", "/createaccount", "/createuser", "/about", "/service",
										"/contact", "/feature", "/team", "/testimonial", "/403", "/404", "/500",
										"/css/**", "/js/**", "/img/**", "/lib/**", "/scss/**", "/error")
								.permitAll().requestMatchers("/dashboard")
								.hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST", "PHARMACIST", "PATIENT")
								.requestMatchers("/appointment/list", "/appointment/cancel/**")
								.hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST", "PATIENT")
								.requestMatchers("/appointment", "/appointment/save")
								.hasAnyRole("ADMIN", "RECEPTIONIST", "PATIENT")
								.requestMatchers("/appointment", "/appointment/**")
								.hasAnyRole("ADMIN", "DOCTOR", "RECEPTIONIST")
								.requestMatchers("/dashboard/pregister", "/dashboard/pregistersubmit",
										"/dashboard/patients", "/dashboard/patient/**")
								.hasAnyRole("ADMIN", "RECEPTIONIST")
								.requestMatchers("/dashboard/dregister", "/dashboard/dregistersubmit",
										"/dashboard/doctors", "/dashboard/doctor/**")
								.hasRole("ADMIN")
								.requestMatchers("/dashboard/prescription", "/dashboard/prsregistersubmit",
										"/prescription/edit/**", "/prescription/update", "/prescription/delete/**")
								.hasAnyRole("ADMIN", "DOCTOR").requestMatchers("/prescription/list")
								.hasAnyRole("ADMIN", "DOCTOR", "PHARMACIST", "PATIENT")
								.requestMatchers("/prescription/dispense/**").hasAnyRole("ADMIN", "PHARMACIST")
								.requestMatchers("/inventory", "/inventory/**").hasAnyRole("ADMIN", "PHARMACIST")
								.requestMatchers("/reports").hasRole("ADMIN")
								.requestMatchers("/dashboard/payment", "/dashboard/billregistersubmit",
										"/dashboard/editBill/**", "/dashboard/updateBill", "/dashboard/deleteBill/**")
								.hasAnyRole("ADMIN", "RECEPTIONIST", "PHARMACIST")
								.requestMatchers("/dashboard/viewBills", "/dashboard/payBill/**")
								.hasAnyRole("ADMIN", "RECEPTIONIST", "PHARMACIST", "PATIENT")
								.requestMatchers("/dashboard/viewMedicalHistory", "/dashboard/history")
								.hasAnyRole("ADMIN", "DOCTOR", "PATIENT")
								.requestMatchers("/dashboard/medicalHistory", "/dashboard/saveMedicalHistory",
										"/dashboard/editMedicalHistory/**", "/dashboard/updateMedicalHistory",
										"/dashboard/deleteMedicalHistory/**")
								.hasAnyRole("ADMIN", "DOCTOR")

								.requestMatchers("/api/**").permitAll()

								.anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/signin").loginProcessingUrl("/signin").usernameParameter("userName")
						.successHandler((request, response, authentication) -> {
							request.getSession().setAttribute("user", authentication.getName());
							request.getSession().removeAttribute("error");
							response.sendRedirect(request.getContextPath() + "/dashboard?loginSuccess");
						}).failureHandler((request, response, exception) -> {
							response.sendRedirect(request.getContextPath() + "/signin?error");
						}).permitAll())
				.exceptionHandling(exceptions -> exceptions.accessDeniedPage("/403"))
				.sessionManagement(session -> session.invalidSessionUrl("/signin?expired").maximumSessions(1)
						.expiredUrl("/signin?expired"))
				.logout(logout -> logout.logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))
						.invalidateHttpSession(true).clearAuthentication(true).logoutSuccessUrl("/signin?logout")
						.permitAll());

		return http.build();
	}
}
