package oeapi.security;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import oeapi.BearerTokenFilter;
import oeapi.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class ApplicationSecurity {
    @Autowired
    private BearerTokenFilter tokenFilter;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Value("${ooapi.security.enabled:false}")
    private boolean securityEnabled;

    @Value("${ooapi.security.mode:restricted}")
    private String endpointSecMode;

    @Value("${app.static.token.allow:false}")
    private boolean staticTokenAllowed;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults());

        if (!securityEnabled) {
            return http.build();
        }

        http.addFilterBefore(tokenFilter, UsernamePasswordAuthenticationFilter.class);
        http.sessionManagement(x -> x.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.authorizeHttpRequests(auth -> {

            // 0. Let the container's internal ERROR dispatch (/error) through.
            //
            // When a request fails with response.sendError(...) - a bad token (401), an
            // unsupported method (405) or media type (415), an unhandled exception (500),
            // any exception the controller advice does not cover - the container
            // re-dispatches it to /error and this chain runs again. BearerTokenFilter is
            // a OncePerRequestFilter and is skipped on that dispatch, so the request is
            // anonymous there and the rules below would turn every such error into 403.
            // Only the container can start an ERROR dispatch; a client calling /error
            // directly is a normal REQUEST dispatch and is still subject to those rules.
            auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();

            // 1. Always‑public endpoints (apply in all modes)
            auth.requestMatchers(HttpMethod.GET, "/health").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/auth/secStatus").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/auth/secMode").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/auth/status").permitAll();

            auth.requestMatchers(HttpMethod.GET, "/*.html").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/css/**").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/img/**").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/js/**").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/_quickdashboard_config.json").permitAll();

            // All /admin/ endpoints need an admin user!
            auth.requestMatchers("/admin/**").hasRole("ADMIN");

            // 2. Mode‑specific logic
            switch (endpointSecMode.toLowerCase()) {

                case "guest":
                    // In guest mode the endpoint is only readable, no updates are possible
                    auth.requestMatchers(HttpMethod.GET, "/**").permitAll();

                    auth.requestMatchers(HttpMethod.POST, "/**").denyAll();
                    auth.requestMatchers(HttpMethod.PUT, "/**").denyAll();
                    auth.requestMatchers(HttpMethod.DELETE, "/**").denyAll();
                    break;

                case "restricted":
                     // In restricted mode the endpoint is readable but need authorization for updates
                    auth.requestMatchers(HttpMethod.GET, "/**").permitAll();

                    auth.requestMatchers("/auth/login").permitAll();
                    auth.requestMatchers("/auth/signup").hasRole("ADMIN");

                    auth.requestMatchers(HttpMethod.POST, "/**").hasAnyRole("ADMIN", "USER");
                    auth.requestMatchers(HttpMethod.PUT, "/**").hasAnyRole("ADMIN", "USER");
                    auth.requestMatchers(HttpMethod.DELETE, "/**").hasAnyRole("ADMIN", "USER");

                    auth.anyRequest().authenticated();
                    break;


                case "none":
                    // No security at all
                    auth.anyRequest().permitAll();
                    break;

                case "private":
                    // The default mode so fall through..

                default:
                    // Everything requires authentication except login/signup
                    auth.requestMatchers("/auth/login").permitAll();
                    auth.requestMatchers("/auth/signup").hasRole("ADMIN");

                    auth.requestMatchers(HttpMethod.POST, "/**").hasAnyRole("ADMIN", "USER");
                    auth.requestMatchers(HttpMethod.PUT, "/**").hasAnyRole("ADMIN", "USER");
                    auth.requestMatchers(HttpMethod.DELETE, "/**").hasAnyRole("ADMIN", "USER");

                    auth.anyRequest().authenticated();
                    break;
            }
        });

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {

        // Built in two steps rather than one chain. userDetailsService() returns the
        // DaoAuthenticationConfigurer, not the builder, so the old chain needed .and() to
        // get back to the builder before calling build(). .and() has been deprecated for
        // removal across the Spring Security 6 line in favour of lambda configuration, and
        // this is the only place in the project that still used it. Naming the builder
        // avoids it without changing what is configured.
        AuthenticationManagerBuilder builder = http.getSharedObject(AuthenticationManagerBuilder.class);

        builder.userDetailsService(customUserDetailsService)
               .passwordEncoder(passwordEncoder());

        return builder.build();
    }
}
