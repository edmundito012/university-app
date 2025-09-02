package pl.dmcs.rkotas.springbootjsp_iwa2025.security;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import pl.dmcs.rkotas.springbootjsp_iwa2025.security.jwt.JwtAuthEntryPoint;
import pl.dmcs.rkotas.springbootjsp_iwa2025.security.jwt.JwtAuthTokenFilter;
import pl.dmcs.rkotas.springbootjsp_iwa2025.security.services.UserDetailsServiceImpl;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

    @Autowired
    UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtAuthEntryPoint unauthorizedHandler;

    @Bean
    public JwtAuthTokenFilter authenticationJwtTokenFilter() {
        return new JwtAuthTokenFilter();
    }

    @Bean
    DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests((auth) -> auth
                        .dispatcherTypeMatchers(DispatcherType.FORWARD).permitAll()
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // CONFIGURACIÓN PARA ASIGNATURAS (SUBJECTS)
                        // Estudiantes pueden ver solo sus asignaturas y todas las disponibles
                        .requestMatchers(HttpMethod.GET, "/subjects/me").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/subjects/available").hasRole("STUDENT")

                        // Profesores pueden ver todas las asignaturas y crear/modificar
                        .requestMatchers(HttpMethod.GET, "/subjects/**").hasRole("TEACHER")
                        .requestMatchers(HttpMethod.POST, "/subjects/**").hasRole("TEACHER")
                        .requestMatchers(HttpMethod.PUT, "/subjects/**").hasRole("TEACHER")
                        .requestMatchers(HttpMethod.DELETE, "/subjects/**").hasRole("TEACHER")

                        //  CONFIGURACIÓN PARA NOTAS (GRADES)
                        // Estudiantes pueden ver solo sus propias notas
                        .requestMatchers(HttpMethod.GET, "/grades/student/me").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/grades/subject/*/me").hasRole("STUDENT")

                        // Profesores pueden ver todas las notas y asignar nuevas
                        .requestMatchers(HttpMethod.GET, "/grades/**").hasRole("TEACHER")
                        .requestMatchers(HttpMethod.POST, "/grades/**").hasRole("TEACHER")
                        .requestMatchers(HttpMethod.PUT, "/grades/**").hasRole("TEACHER")
                        .requestMatchers(HttpMethod.DELETE, "/grades/**").hasRole("TEACHER")

                        // CONFIGURACIÓN PARA SOLICITUDES DE ASIGNATURAS
                        // Estudiantes pueden solicitar asignaturas y ver sus solicitudes
                        .requestMatchers(HttpMethod.POST, "/subject-requests/request/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/subject-requests/my-requests").hasRole("STUDENT")

                        // Profesores pueden gestionar solicitudes
                        .requestMatchers("/subject-requests/**").hasRole("TEACHER")

                        // === CONFIGURACIÓN PARA ESTUDIANTES ===
                        // Solo profesores pueden gestionar estudiantes via REST
                        .requestMatchers("/students/**").hasRole("TEACHER")

                        // Formularios web (si los necesitas)
                        .requestMatchers("/student/**").authenticated()

                        // Todo lo demás requiere autenticación
                        .anyRequest().authenticated()
                )
                .exceptionHandling(unauthorized -> unauthorized
                        .authenticationEntryPoint(unauthorizedHandler)
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}