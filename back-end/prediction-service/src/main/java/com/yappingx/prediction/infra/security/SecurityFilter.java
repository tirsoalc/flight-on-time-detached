
package com.yappingx.prediction.infra.security;

import com.yappingx.prediction.domain.user.UserRepository;
import com.yappingx.prediction.domain.user.dto.UserDetailsResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;

@Slf4j
@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserRepository repository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        log.debug("Processing security filter for URI: {}", request.getRequestURI());

        boolean requiresAuth = !Arrays.asList(SecurityConfigurations.ENDPOINTS_GET_NO_AUTH).contains(request.getRequestURI()) &&
                               !Arrays.asList(SecurityConfigurations.ENDPOINTS_POST_NO_AUTH).contains(request.getRequestURI());

        if (requiresAuth) {
            log.debug("Endpoint requires authentication, checking token");
            var jwtToken = recoverToken(request);

            if (jwtToken != null) {
                log.debug("JWT token present, validating...");
                try {
                    var subject = tokenService.getSubject(jwtToken);
                    var user = repository.findByEmailAndActiveTrue(subject);

                    if (user.isPresent()) {
                        UserDetailsImpl userDetails = new UserDetailsImpl(user.get());
                        var authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                        SecurityContextHolder.getContext().setAuthentication(authentication);

                        UserDetailsResponse usuarioResponseDTO = new UserDetailsResponse(user.get());
                        log.debug("Token validated successfully for user: {} with profiles: {}",
                                 usuarioResponseDTO.email(),
                                 usuarioResponseDTO.profiles().stream().map(p -> p.name()).toList());
                    } else {
                        log.warn("User not found or inactive for token subject: {}", subject);
                    }
                } catch (Exception e) {
                    log.error("Error validating JWT token", e);
                }
            } else {
                log.debug("No JWT token present in request");
            }
        } else {
            log.debug("Endpoint does not require authentication: {}", request.getRequestURI());
        }

        filterChain.doFilter(request, response);
    }

    private String recoverToken(HttpServletRequest request) {
        var authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }

}

