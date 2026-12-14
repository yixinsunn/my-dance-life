package com.yixinsunn.mydancelife.domain

data class AlbumRow(
    val album: Album,
    val depth: Int
)

object AlbumTreeFlattener {

    fun flatten(albums: List<Album>): List<AlbumRow> {
        val byParent = albums.groupBy { it.parentId }
        val rows = mutableListOf<AlbumRow>()

        fun walk(parentId: Long?, depth: Int) {
            byParent[parentId]
                .orEmpty()
                .sortedWith(compareBy({ it.sortOrder }, { it.id }))
                .forEach { album ->
                    rows += AlbumRow(album, depth)
                    walk(album.id, depth + 1)
                }
        }

        walk(null, 0)
        return rows
    }
}
