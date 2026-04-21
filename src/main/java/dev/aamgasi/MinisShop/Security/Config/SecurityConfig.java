    package dev.aamgasi.MinisShop.Security.Config;

    import dev.aamgasi.MinisShop.Security.JWT.JWTFilter;
    import dev.aamgasi.MinisShop.Service.CustomUserDetailsService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;
    import org.springframework.security.authentication.AuthenticationManager;
    import org.springframework.security.authentication.AuthenticationProvider;
    import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
    import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
    import org.springframework.security.config.annotation.web.builders.HttpSecurity;
    import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
    import org.springframework.security.config.http.SessionCreationPolicy;
    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.security.web.SecurityFilterChain;
    import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


    import static org.springframework.security.config.Customizer.withDefaults;

    @Configuration
    @EnableWebSecurity
    public class SecurityConfig {


        @Autowired
        private CustomUserDetailsService userDetailsService;

        @Autowired
        private JWTFilter jwtFilter;

        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }
        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
            return config.getAuthenticationManager();
        }

        @Bean
        public AuthenticationProvider authProvider(){
            DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
            provider.setUserDetailsService(userDetailsService);
            provider.setPasswordEncoder(passwordEncoder());
            return provider;
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            return http
                    .cors(withDefaults())
                    .csrf((csrf) -> csrf.disable())
                    .authorizeHttpRequests( auth ->
                            {
                                auth.requestMatchers("/api/shop/**","/api/auth/**").permitAll();
                                auth.requestMatchers("/api/stripe/webhook/**").permitAll();
                                auth.requestMatchers("/api/shop/checkout").authenticated();
                                auth.requestMatchers("/api/shop/checkout-commission").authenticated();
                                auth.requestMatchers("/api/shop/user/transactions").authenticated();
                                auth.requestMatchers("/api/admin/**").hasAuthority("ADMIN");
                                auth.anyRequest().authenticated();
                            }
                    )
                    .sessionManagement((session) -> session
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                    )
                    .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                    .build();
        }
    }
