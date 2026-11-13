package com.vishwas.bms.filter;

import com.vishwas.bms.context.TenantContext;
import com.vishwas.bms.service.JwtService;
import com.vishwas.bms.service.TenantRegistry;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JwtTenantFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TenantRegistry tenantRegistry;
    private final UserDetailsService userDetailsService;

    public JwtTenantFilter(JwtService jwtService, TenantRegistry tenantRegistry , UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.tenantRegistry = tenantRegistry;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        try {
            String token = readCookie(req, "access_token");
            if (token != null) {
                try {
                    Claims claims = jwtService.parse(token);

                    String tid = claims.get("tid", String.class);
                    UUID tenantId = UUID.fromString(tid);// verifies signature + expiry

                    String schema = tenantRegistry.schemaFor(tenantId); // runs on public (context still empty)

                    UUID userId = UUID.fromString(claims.getSubject());
                    TenantContext.setTenant(schema);

                    List<String> roles = claims.get("role", List.class);

                    Collection<GrantedAuthority> authorities = roles.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList());

                    var auth = new UsernamePasswordAuthenticationToken(
                            userId, null,
                            authorities);

                    auth.setDetails(tenantId);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } catch (JwtException | IllegalStateException e) {

                    System.err.println(
                            "JWT processing failed: "
                                    + e.getClass().getSimpleName()
                                    + ": " + e.getMessage()
                    );
                    SecurityContextHolder.clearContext();   // Security will reject protected routes
                }
            }
            chain.doFilter(req, res);
        } finally {
            TenantContext.clear();                          // never leak into the next request on this thread
        }
    }

    private String readCookie(HttpServletRequest req, String name) {
        if (req.getCookies() == null) return null;
        return Arrays.stream(req.getCookies())
                .filter(c -> c.getName().equals(name))
                .map(Cookie::getValue).findFirst().orElse(null);
    }
}
