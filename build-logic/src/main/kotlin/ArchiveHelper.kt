package rarecreeper

import org.gradle.api.file.ArchiveOperations
import org.gradle.api.file.FileSystemLocation
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.bundling.Jar
import javax.inject.Inject

interface ArchiveOpsBridge {
    @get:Inject
    val archiveOperations: ArchiveOperations
}

fun Jar.fromZipFile(
    ops: ArchiveOperations,
    fileProvider: Provider<out FileSystemLocation>
) {
    from(fileProvider.map { loc -> ops.zipTree(loc.asFile) })
}

fun Jar.fromZipFiles(
    ops: ArchiveOperations,
    filesProvider: Provider<Set<FileSystemLocation>>,
    excludes: List<String> = emptyList()
) {
    from(filesProvider.map { files ->
        files.map { loc ->
            val tree = ops.zipTree(loc.asFile)
            if (excludes.isEmpty()) tree else tree.matching { exclude(excludes) }
        }
    })
}
