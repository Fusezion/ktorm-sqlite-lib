package dev.lyric.ktorm.sqlite.repository

import org.ktorm.database.Database
import org.ktorm.dsl.AssignmentsBuilder
import org.ktorm.dsl.batchInsert
import org.ktorm.dsl.delete
import org.ktorm.dsl.deleteAll
import org.ktorm.dsl.insert
import org.ktorm.dsl.update
import org.ktorm.entity.count
import org.ktorm.entity.filter
import org.ktorm.entity.find
import org.ktorm.entity.sequenceOf
import org.ktorm.entity.toList
import org.ktorm.schema.BaseTable
import org.ktorm.schema.ColumnDeclaring

abstract class BasicRepository<E : Any, T : BaseTable<E>>(
	protected val database: Database,
	protected val table: T
) : Repository<E, T> {

	protected val sequence get() = database.sequenceOf(table)

	override fun findAll(): List<E> = sequence.toList()

	override fun findOne(predicate: (T) -> ColumnDeclaring<Boolean>): E? = sequence.find(predicate)

	override fun findWhere(predicate: (T) -> ColumnDeclaring<Boolean>): List<E> = sequence.filter(predicate).toList()

	override fun count(): Int = sequence.count()

	override fun count(predicate: (T) -> ColumnDeclaring<Boolean>): Int = sequence.count(predicate)

	protected abstract fun AssignmentsBuilder.assign(table: T, entity: E)

	protected abstract fun identify(table: T, entity: E): ColumnDeclaring<Boolean>

	override fun insert(entity: E) {
		database.insert(table) { assign(table, entity) }
	}

	override fun save(entity: E) {
		if (performUpdate(entity) == 0) {
			insert(entity)
		}
	}

	override fun saveAll(entities: Iterable<E>) {
		val list = entities.toList()
		if (list.isEmpty()) return
		database.batchInsert(table) {
			for (entity in list) {
				item { assign(table, entity) }
			}
		}
	}

	override fun update(entity: E) {
		performUpdate(entity)
	}

	override fun updateWhere(
		predicate: (T) -> ColumnDeclaring<Boolean>,
		assignments: AssignmentsBuilder.(T) -> Unit
	) {
		database.update(table) {
			assignments(it)
			where { predicate(it) }
		}
	}

	override fun updateEverything(assignments: AssignmentsBuilder.(T) -> Unit) {
		database.update(table) {
			assignments(it)
		}
	}

	private fun performUpdate(entity: E): Int = database.update(table) {
		assign(it, entity)
		where { identify(it, entity) }
	}

	override fun delete(entity: E) {
		database.delete(table) { identify(it, entity) }
	}

	override fun deleteAll(entities: Iterable<E>) {
		database.useTransaction {
			entities.forEach { delete(it) }
		}
	}

	override fun deleteWhere(predicate: (T) -> ColumnDeclaring<Boolean>) {
		database.delete(table, predicate)
	}

	override fun deleteEverything() {
		database.deleteAll(table)
	}

}