package com.yoesuv.mynote.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.User
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtService: JwtService
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }

        if (SecurityContextHolder.getContext().authentication == null) {
            val token = authHeader.substring(7)
            val claims = jwtService.parseClaims(token)
            val email = claims?.subject
            val userId = (claims?.get("id") as? Number)?.toLong()

            if (claims != null && !email.isNullOrBlank() && userId != null) {
                val authorities = emptyList<org.springframework.security.core.authority.SimpleGrantedAuthority>()
                val userDetails = User.builder()
                    .username(email)
                    .password("")
                    .authorities(authorities)
                    .build()

                val authentication = UsernamePasswordAuthenticationToken(
                    userDetails,
                    userId,
                    userDetails.authorities
                )

                SecurityContextHolder.getContext().authentication = authentication
            }
        }

        filterChain.doFilter(request, response)
    }

}
