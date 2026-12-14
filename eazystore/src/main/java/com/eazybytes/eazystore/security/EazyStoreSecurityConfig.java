package com.eazybytes.eazystore.security;


import com.eazybytes.eazystore.filter.JWTTokenValidatorFilter;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.filters.HttpHeaderSecurityFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

import static org.springframework.security.config.Customizer.withDefaults;


@Configuration
@RequiredArgsConstructor
public class EazyStoreSecurityConfig {

    private final List<String> publicPaths;



    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http)
        throws Exception{
            return
                    //http.csrf(csrfConfig->csrfConfig.disable())
                    //.cors(corsConfig->corsConfig.configurationSource(corsConfigurationSource()))
//                    http.csrf(csrfConfig -> csrfConfig.
//                                    csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
//                                    .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                    http.csrf(csrfConfig -> csrfConfig.disable())
                            .cors(Customizer.withDefaults())
                    .authorizeHttpRequests((requests)->{
                        publicPaths.forEach(path->requests.requestMatchers(path).permitAll());
                        requests.requestMatchers("/api/v1/admin/**").hasRole("ADMIN");
                                requests.requestMatchers("/eazystore/actuator/**").hasRole("OPS_ENG");
                                requests.requestMatchers("/swagger-ui.html", "/swagger-ui/**",
                                        "/v3/api-docs/**").hasAnyRole("DEV_ENG","QA_ENG");
                        requests.anyRequest().hasAnyRole("USER", "ADMIN");
                    }
                    )
                    .addFilterBefore(new JWTTokenValidatorFilter(publicPaths), BasicAuthenticationFilter.class)
                    .formLogin(withDefaults())
                    .httpBasic(withDefaults()).build();

                    }

//    @Bean
//    public UserDetailsService userDetailsService() {
//        var user1 = User.builder().username("madan")
//                .password("$2a$12$vsi964EvG80PyZfavERimu1jX7rbTNjjj7SaGr8waXq3zwZX2kXqm").roles("USER").build();
//        var user2 = User.builder().username("admin")
//                .password("$2a$12$neiGI7viF8rIb8YBgniWruvNZSQNqtG4F3Mt3631ehov0BEk/N9vO").roles("USER","ADMIN").build();
//        return new InMemoryUserDetailsManager(user1, user2);
//    }
//
//
//
//    @Bean
//    public AuthenticationManager authenticationManager(
//            UserDetailsService userDetailsService,PasswordEncoder passwordEncoder
//    ){
//        var daoAuthenticationProvider=new DaoAuthenticationProvider(userDetailsService);
//        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
//        var providerManager=new ProviderManager(daoAuthenticationProvider);
//        return providerManager;
//    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationProvider authenticationProvider) {
        var providerManager = new ProviderManager(authenticationProvider);
        return providerManager;
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CompromisedPasswordChecker compromisedPasswordChecker() {
        return new HaveIBeenPwnedRestApiPasswordChecker();
    }


}
