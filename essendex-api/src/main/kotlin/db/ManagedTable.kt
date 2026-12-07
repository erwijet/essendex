package dev.holewinski.essendex.db

import io.github.classgraph.ClassGraph
import org.jetbrains.exposed.sql.Table

annotation class ManagedTable {
    companion object {
        fun getAll() =
            ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .acceptPackages("dev.holewinski.essendex")
                .scan()
                .use { scan ->
                    scan
                        .getClassesWithAnnotation(ManagedTable::class.qualifiedName)
                        .filter { it.isStandardClass }
                        .loadClasses()
                        .mapNotNull { runCatching { it.kotlin.objectInstance as? Table }.getOrNull() }
                }
    }
}
