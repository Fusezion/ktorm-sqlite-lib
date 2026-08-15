package dev.lyric.ktorm.sqlite.repository

import org.ktorm.dsl.AssignmentsBuilder
import org.ktorm.schema.BaseTable
import org.ktorm.schema.ColumnDeclaring

interface Repository<E : Any, T : BaseTable<E>> {

	fun findAll(): List<E>

	fun findOne(predicate:  (T) -> ColumnDeclaring<Boolean>): E?

	fun findWhere(predicate: (T) -> ColumnDeclaring<Boolean>): List<E>

	fun count(): Int

	fun count(predicate: (T) -> ColumnDeclaring<Boolean>): Int

	fun save(entity: E)

	fun saveAll(entities: Iterable<E>)

	fun insert(entity: E)

	fun update(entity: E)

	fun updateWhere(predicate: (T) -> ColumnDeclaring<Boolean>, assignments: AssignmentsBuilder.(T) -> Unit)

	fun updateEverything(assignments: AssignmentsBuilder.(T) -> Unit)

	fun delete(entity: E)

	fun deleteAll(entities: Iterable<E>)

	fun deleteWhere(predicate: (T) -> ColumnDeclaring<Boolean>)

	fun deleteEverything()

}
