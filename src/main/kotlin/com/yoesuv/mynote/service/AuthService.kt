package com.yoesuv.mynote.service

import com.yoesuv.mynote.domain.User
import com.yoesuv.mynote.dto.auth.AuthResponse
import com.yoesuv.mynote.dto.auth.LoginRequest
import com.yoesuv.mynote.dto.auth.RegisterRequest
import com.yoesuv.mynote.exception.errors.InvalidCredentialsException
import com.yoesuv.mynote.exception.errors.UserAlreadyExistsException
import com.yoesuv.mynote.repository.UserRepository
import com.yoesuv.mynote.security.JwtService
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        val email = request.email
        if (userRepository.existsByEmail(email)) {
            throw UserAlreadyExistsException(email)
        }

        val user = User(
            fullName = request.fullName,
            email = email,
            passwordHash = passwordEncoder.encode(request.password)
        )

        val savedUser = try {
            userRepository.saveAndFlush(user)
        } catch (e: DataIntegrityViolationException) {
            throw UserAlreadyExistsException(email)
        }

        val userId = savedUser.id!!
        val token = jwtService.generateToken(savedUser.email, userId)

        return AuthResponse(
            token = token,
            userId = userId,
            fullName = savedUser.fullName,
            email = savedUser.email
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByEmail(request.email)
            ?: throw InvalidCredentialsException()

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw InvalidCredentialsException()
        }

        val userId = user.id!!
        val token = jwtService.generateToken(user.email, userId)

        return AuthResponse(
            token = token,
            userId = userId,
            fullName = user.fullName,
            email = user.email
        )
    }
}
