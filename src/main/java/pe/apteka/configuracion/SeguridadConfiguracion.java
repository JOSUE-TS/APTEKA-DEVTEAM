package pe.apteka.configuracion;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfiguracion {
    @Bean
    SecurityFilterChain configurarAcceso(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/", "/login", "/estilos/**", "/imagenes/**", "/js/**").permitAll()
                .requestMatchers("/usuarios/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/productos/**").hasAnyRole("ADMINISTRADOR", "ALMACEN")
                .requestMatchers("/proveedores/**", "/entradas/**", "/inventario/**")
                    .hasAnyRole("ADMINISTRADOR", "ALMACEN")
                .requestMatchers("/clientes/**", "/pedidos/guardar")
                    .hasAnyRole("ADMINISTRADOR", "VENTAS")
                .requestMatchers("/pedidos/*/preparar", "/pedidos/*/despachar", "/pedidos/*/cancelar")
                    .hasAnyRole("ADMINISTRADOR", "ALMACEN")
                .requestMatchers("/pedidos/**")
                    .hasAnyRole("ADMINISTRADOR", "ALMACEN", "VENTAS")
                .requestMatchers("/incidencias/*/resolver")
                    .hasAnyRole("ADMINISTRADOR", "ALMACEN")
                .requestMatchers("/incidencias/**")
                    .hasAnyRole("ADMINISTRADOR", "ALMACEN", "VENTAS")
                .requestMatchers("/reportes/**")
                    .hasAnyRole("ADMINISTRADOR", "ALMACEN", "GERENTE")
                .requestMatchers("/inicio").authenticated()
                .anyRequest().authenticated())
                .formLogin(formulario -> formulario
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("nombreUsuario")
                        .passwordParameter("clave")
                        .defaultSuccessUrl("/inicio", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(salida -> salida
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?salio")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID"))
                .exceptionHandling(excepciones -> excepciones.accessDeniedPage("/sin-permiso"));
        return http.build();
    }

    @Bean
    PasswordEncoder codificadorContrasenas() {
        return new BCryptPasswordEncoder();
    }
}
