package com.yoesuv.mynote.repository

import com.yoesuv.mynote.domain.Note
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface NoteRepository : JpaRepository<Note, Long> {
    fun findByCategoryId(categoryId: Long): List<Note>
    fun findByUserId(userId: Long): List<Note>
    fun findByIdAndUserId(id: Long, userId: Long): Note?
    fun findByUserIdAndCategoryId(userId: Long, categoryId: Long): List<Note>

    @Modifying
    @Query("update Note n set n.category = null where n.category.id = :categoryId")
    fun clearCategoryReferences(@Param("categoryId") categoryId: Long): Int
}