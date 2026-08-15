package dev.lyric.ktorm.sqlite.repository

import org.ktorm.database.Database
import org.ktorm.dsl.AssignmentsBuilder
import org.ktorm.dsl.delete
import org.ktorm.dsl.deleteAll
import org.ktorm.dsl.update
import org.ktorm.entity.Entity
import org.ktorm.entity.add
import org.ktorm.entity.count
import org.ktorm.entity.filter
import org.ktorm.entity.find
import org.ktorm.entity.sequenceOf
import org.ktorm.entity.toList
import org.ktorm.schema.ColumnDeclaring
import org.ktorm.schema.Table
import java.sql.SQLException

abstract class EntityRepository<E : Entity<E>, T : Table<E>>(
	protected val database: Database,
	protected val table: T,
) : Repository<E, T> {

	protected val sequence get() = database.sequenceOf(table)

	override fun findAll(): List<E> = sequence.toList()

	override fun findOne(predicate: (T) -> ColumnDeclaring<Boolean>): E? = sequence.find(predicate)

	override fun findWhere(predicate: (T) -> ColumnDeclaring<Boolean>): List<E> = sequence.filter(predicate).toList()

	override fun count(): Int = sequence.count()

	override fun count(predicate: (T) -> ColumnDeclaring<Boolean>): Int = sequence.count(predicate)

	override fun insert(entity: E) {
		sequence.add(entity)
	}

	override fun save(entity: E) {
		val affected = try {
			entity.flushChanges()
		} catch (_: SQLException) {
			0
		}
		if (affected == 0) insert(entity)
	}

	override fun saveAll(entities: Iterable<E>) {
		database.useTransaction {
			entities.forEach { sequence.add(it) }
		}
	}

	override fun update(entity: E) {
		entity.flushChanges()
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

	override fun delete(entity: E) {
		entity.delete()
	}

	override fun deleteAll(entities: Iterable<E>) {
		database.useTransaction {
			entities.forEach { it.delete() }
		}
	}

	override fun deleteWhere(predicate: (T) -> ColumnDeclaring<Boolean>) {
		database.delete(table, predicate)
	}

	override fun deleteEverything() {
		database.deleteAll(table)
	}

}