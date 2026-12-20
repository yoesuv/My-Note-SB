package com.yoesuv.mynote.security

import com.yoesuv.mynote.config.JwtProperties
import io.jsonwebtoken.Claims
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.io.Decoders
import io.jsonwebtoken.security.Keys
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey

@Service
class JwtService(
    private val jwtProperties: JwtProperties
) {

    private fun getSigningKey(): SecretKey {
        val keyBytes = Decoders.BASE64.decode(jwtProperties.secret)
        return Keys.hmacShaKeyFor(keyBytes)
    }

    fun generateToken(email: String, userId: Long): String {
        val now = Date()
        val expirationDate = Date(now.time + jwtProperties.expiration)

        return Jwts.builder()
            .subject(email)
            .claim("id", userId)
            .issuedAt(now)
            .expiration(expirationDate)
            .signWith(getSigningKey())
            .compact()
    }

    /**
     * Parses and validates the token once. Returns null when the token is malformed,
     * has an invalid signature, is expired, or is otherwise invalid.
     */
    fun parseClaims(token: String): Claims? {
        return try {
            val claims = extractAllClaims(token)
            if (claims.expiration.before(Date())) null else claims
        } catch (e: JwtException) {
            logger.debug("Invalid JWT token: {}", e.message)
            null
        } catch (e: IllegalArgumentException) {
            logger.debug("Invalid JWT token: {}", e.message)
            null
        }
    }

    private fun extractAllClaims(token: String): Claims {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .payload
    }

    private companion object {
        private val logger = LoggerFactory.getLogger(JwtService::class.java)
    }
}
