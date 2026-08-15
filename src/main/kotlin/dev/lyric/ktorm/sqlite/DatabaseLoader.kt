package dev.lyric.ktorm.sqlite

import org.ktorm.database.Database
import java.io.File

object DatabaseLoader {

	fun load(path: String): Database {
		File(path).absoluteFile.parentFile?.mkdirs()
		return Database.connect(
			url = "jdbc:sqlite:$path",
			driver = "org.sqlite.JDBC",
		)
	}

	fun load(file: File): Database = load(file.path)

	fun loadInMemory(): Database = Database.connect(
		url = "jdbc:sqlite::memory:",
		driver = "org.sqlite.JDBC",
	)

}
