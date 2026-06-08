package com.api.gateway.security;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter{
    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // 1. Validar si la petición no trae la cabecera estándar de tipo Bearer
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extraer el token (quitando los primeros 7 caracteres: "Bearer ")
        jwt = authHeader.substring(7);
        username = jwtService.extractUsername(jwt);

        // 3. Si viene un usuario y no está ya autenticado en el hilo de ejecución actual
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // Verificamos si el token no ha sido alterado ni ha expirado
            if (jwtService.isTokenValid(jwt, username)) {
                
                // Extraemos los roles guardados dentro de los Claims del JWT
                @SuppressWarnings("unchecked")
                Set<String> roles = jwtService.extractClaim(jwt, claims -> claims.get("roles", Set.class));
                
                // Mapeamos los roles al formato que entiende Spring Security (SimpleGrantedAuthority)
                List<SimpleGrantedAuthority> authorities = roles.stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

                // Creamos el contenedor de autenticación con el usuario y sus permisos
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // Guardamos el token de autenticación en el contexto para que las rutas queden liberadas
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Continuar el camino hacia el controlador u otros filtros
        filterChain.doFilter(request, response);
    }
}
