package dev.lyric.ktorm.sqlite

import dev.lyric.ktorm.sqlite.repository.Repository
import org.ktorm.database.Database
import kotlin.reflect.KClass

class RepositoryManager(val database: Database) {

	private val repositories = mutableMapOf<KClass<out Repository<*, *>>, Repository<*, *>>()

	fun <R : Repository<*, *>> registerRepository(repository: R): R {
		repositories[repository::class] = repository
		return repository
	}

	fun <R : Repository<*, *>> registerRepository(factory: (Database) -> R): R =
		registerRepository(factory(database))

	@Suppress("UNCHECKED_CAST")
	fun <R : Repository<*, *>> getRepository(type: KClass<R>): R =
		repositories[type] as? R
			?: error("No repository of type ${type.simpleName} has been registered.")

	inline fun <reified R : Repository<*, *>> getRepository(): R = getRepository(R::class)

	fun isRegistered(type: KClass<out Repository<*, *>>): Boolean = repositories.containsKey(type)

}
