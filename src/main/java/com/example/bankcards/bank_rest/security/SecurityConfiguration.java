package com.example.bankcards.bank_rest.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.cors.CorsConfiguration;

import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration
{
    @Bean
    JwtEncoder jwtEncoder(@Value("${security.jwt.secret-key}") String jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey.getBytes()));
    }

    @Bean
    JwtDecoder jwtDecoder(@Value("${security.jwt.secret-key}") String jwtKey) {
        byte[] bytes = jwtKey.getBytes();
        SecretKeySpec originalKey = new SecretKeySpec(bytes, 0, bytes.length, "HmacSHA256");
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder
                                              .withSecretKey(originalKey).macAlgorithm(MacAlgorithm.HS256).build();

        jwtDecoder.setJwtValidator(token1 -> token1.getExpiresAt().isAfter(
                Instant.now()) ?
                                             OAuth2TokenValidatorResult.success() :
                                             OAuth2TokenValidatorResult.failure());

        return jwtDecoder;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain loginSecurityFilterChain(HttpSecurity http) throws Exception
    {
        http
                .securityMatcher(request -> {
                    String path = request.getServletPath();
                    if (request.getPathInfo() != null) path += request.getPathInfo();
                    AntPathMatcher matcher = new AntPathMatcher();
                    return matcher.match("/api/v1/authenticate", path);
                })
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                .authorizeHttpRequests(a -> a.anyRequest().permitAll());

        return http.build();
    }

    @Bean
    @Order(2)
    @Profile("!prod")
    public SecurityFilterChain apiDocsFilterChain(HttpSecurity http) throws Exception
    {
        http
                .securityMatcher(request -> {
                    String path = request.getServletPath();
                    if (request.getPathInfo() != null) path += request.getPathInfo();
                    AntPathMatcher matcher = new AntPathMatcher();
                    return matcher.match("/v3/api-docs/**", path) ||
                            matcher.match("/swagger-ui/**", path) ||
                            matcher.match("/swagger-ui.html", path);
                })
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                .authorizeHttpRequests(a -> a.anyRequest().permitAll());

        return http.build();
    }

    @Bean
    @Order(3)
    @Profile("!prod")
    public SecurityFilterChain h2ConsoleSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(request -> {
                    String path = request.getServletPath();
                    if (request.getPathInfo() != null) path += request.getPathInfo();
                    return new AntPathMatcher().match("/h2-console/**", path);
                })
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                .authorizeHttpRequests(a -> a.anyRequest().permitAll());

        return http.build();
    }



    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(request -> {
                    var corsConfiguration = new CorsConfiguration();
                    corsConfiguration.setAllowedOriginPatterns(List.of("*"));
                    corsConfiguration.setAllowedMethods(List.of("*"));
                    corsConfiguration.setAllowedHeaders(List.of("*"));
                    corsConfiguration.setAllowCredentials(true);
                    corsConfiguration.setMaxAge(1800L);
                    return corsConfiguration;
                }))
                .sessionManagement(sm ->
                                           sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth ->
                                                    auth
                                                   .requestMatchers("/api/v1/users/management")
                                                   .hasAuthority("ADMIN")
                                                   .requestMatchers("/api/v1/cards/management")
                                                   .hasAuthority("ADMIN")
                                                   .requestMatchers("/api/v1/transfer")
                                                   // TODO: Remove admin role
                                                   .hasAnyAuthority("ADMIN", "USER")
                                                   .requestMatchers("/api/v1/cards")
                                                    // TODO: Remove admin role
                                                   .hasAnyAuthority("USER", "ADMIN")
                                                   .requestMatchers("/api/**")
                                                   .authenticated()
                )
                .oauth2ResourceServer((oauth2) ->
                                              oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//    @Bean
//    public UserDetailsService userDetailsService(DataSource dataSource)
//    {
//        return new JdbcUserDetailsManager(dataSource);
//    }

//    @Bean
//    public AuthenticationProvider authenticationProvider(
//            UserDetailsService userDetailsService,
//            PasswordEncoder passwordEncoder
//    )
//    {
//        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
//        provider.setPasswordEncoder(passwordEncoder);
//        return provider;
//    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception
    {
        return config.getAuthenticationManager();
    }
}