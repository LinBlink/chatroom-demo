package my.test.chatroombackend.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.service.IUserService;
import my.test.chatroombackend.util.JwtUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 8:51 AM
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    private final IUserService userService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        // 没有 JWT 直接通过
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(
                    request,
                    response
            );
            return;
        }

        String token = null;
        String username = null;
        String type = null;

        try {
            token = authHeader.substring(7);
            username = jwtUtil.extractUsername(token);
            type = jwtUtil.extractType(token);
        } catch (Exception e) {
            response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED
            );
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter()
                    .write("{" +
                            "\"code\":401," +
                            "\"message\":\"认证失败，请重新登录\"" +
                            "}");
            return;
        }

        // 有 JWT 要校验
        if (!"access".equals(type)) {
            response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED
            );
            return;
        }

        // JWT 有用户，存入上下文
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.validateToken(token)) {

                UserDetails userDetails = userService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(
                        authentication
                );


            }
        }

        filterChain.doFilter(request, response);

    }
}
