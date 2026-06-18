package com.minimarketx.minimarket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.minimarketx.service.EmpleadoDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private EmpleadoDetailsService empleadoDetailsService;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(empleadoDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authProvider())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/db-check", "/css/**", "/js/**", "/img/**").permitAll()
                .requestMatchers("/empleados/**", "/roles/**").hasRole("ADMIN")
                .requestMatchers("/proveedores/**").hasAuthority("PERM_PROVEEDORES")
                .requestMatchers("/compras/**").hasAuthority("PERM_COMPRAS")
                .requestMatchers("/reportes/**").hasAuthority("PERM_REPORTES")
                .requestMatchers("/productos/**", "/categorias/**").hasAuthority("PERM_INVENTARIO")
                .requestMatchers("/clientes/**").hasAuthority("PERM_CLIENTES")
                .requestMatchers("/ventas/**").hasAuthority("PERM_VENTAS")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("usuario")
                .passwordParameter("password")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            );

        return http.build();
    }
}
