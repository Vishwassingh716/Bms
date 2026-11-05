//package com.vishwas.bms.filter;
//
//import com.vishwas.bms.service.JwtService;
//import io.jsonwebtoken.JwtException;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.Cookie;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//
////@Component
//public class JwtAuthenticationFilter extends OncePerRequestFilter {
//
//    private final JwtService jwtService;
//    private final UserDetailsService userDetailsService;
//
//    @Override
//    protected boolean shouldNotFilter(HttpServletRequest request) {
//        return request.getServletPath().startsWith("/auth/");
//    }
//
//    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
//        this.jwtService = jwtService;
//        this.userDetailsService = userDetailsService;
//    }
//
//    private String getTokenFromCookie(HttpServletRequest request){
//        Cookie[] cookies = request.getCookies();
//
//        if (cookies == null) {
//            return null;
//        }
//
//        for(Cookie cookie : cookies){
//            if("access_token".equals(cookie.getName())){
//                return cookie.getValue();
//            }
//        }
//
//        return null ;
//    }
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//
////        String authHeader = request.getHeader("Authorization");
////
////        if(authHeader==null || !authHeader.startsWith("Bearer ")){
////            filterChain.doFilter(request,response);
////            return;
////        }
////
////        String token = authHeader.substring(7);
//
//        String token = getTokenFromCookie(request);
//
//        try {
//
//            String username = jwtService.extractusername(token);
//            if(username!=null && SecurityContextHolder.getContext().getAuthentication() == null){
//                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
//
//                if(jwtService.isTokenValid(token,userDetails)){
//
//                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
//                            userDetails,
//                            null,
//                            userDetails.getAuthorities()
//                    );
//
//
//                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//
//                    SecurityContextHolder.getContext().setAuthentication(authentication);
//                }
//
//            }
//        }
//        catch (JwtException | IllegalArgumentException ex){
//            //jwt is invalid
//        }
//
//        filterChain.doFilter(request,response);
//
//
//
//    }
//}
