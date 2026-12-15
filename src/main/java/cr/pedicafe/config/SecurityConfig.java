package cr.pedicafe.config;

import cr.pedicafe.domain.Rol;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Rutas públicas: no requieren iniciar sesión
    public static final String[] PUBLIC_URLS = {"/", "/menu", "/menu/**",
        "/carrito", "/carrito/**",
        "/login", "/registro", "/acceso-denegado", "/error",
        "/css/**", "/js/**", "/img/**", "/webjars/**",
        "/favicon.ico"};

    // Rutas para el rol "CLIENTE": sus propios pedidos
    public static final String[] CLIENTE_URLS = {"/pedidos/**"};

    // Rutas para el rol "CAJERO": módulo de cobro
    public static final String[] CAJERO_URLS = {"/caja/**", "/pagos/**"};

    // Rutas para el rol "BARISTA": módulo de preparación
    public static final String[] BARISTA_URLS = {"/barista/**"};

    // Rutas para el rol "ADMINISTRADOR": usuarios, inventario, recetas y reportes
    public static final String[] ADMIN_URLS = {"/admin/usuarios/**", "/admin/roles/**",
        "/admin/productos/**", "/admin/categorias/**",
        "/admin/unidades-medida/**",
        "/admin/inventario/**", "/admin/recetas/**",
        "/admin/reportes/**"};

    // Rutas para todo el personal (administrador, barista y cajero)
    public static final String[] PERSONAL_URLS = {"/admin", "/admin/**",
        "/detalle-pedido/**"};

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // El orden importa: primero las rutas más específicas y al final las generales.
        // Si un usuario escribe a mano una ruta que no le corresponde,
        // se le envía a la página de acceso denegado.
        http
            .authorizeHttpRequests(request -> request
                .requestMatchers(PUBLIC_URLS).permitAll()
                .requestMatchers(CLIENTE_URLS).hasRole(Rol.CLIENTE)
                .requestMatchers(CAJERO_URLS).hasAnyRole(Rol.CAJERO, Rol.ADMINISTRADOR)
                .requestMatchers(BARISTA_URLS).hasAnyRole(Rol.BARISTA, Rol.ADMINISTRADOR)
                .requestMatchers(ADMIN_URLS).hasRole(Rol.ADMINISTRADOR)
                .requestMatchers(PERSONAL_URLS).hasAnyRole(Rol.ADMINISTRADOR, Rol.BARISTA, Rol.CAJERO)
                // Cualquier otra ruta (perfil, redirigir...) solo con sesión iniciada
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                .defaultSuccessUrl("/redirigir")
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?salir")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acceso-denegado")
            );

        return http.build();
    }
}
