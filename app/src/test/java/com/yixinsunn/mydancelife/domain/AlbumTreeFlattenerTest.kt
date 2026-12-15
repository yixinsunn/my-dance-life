package com.yixinsunn.mydancelife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AlbumTreeFlattenerTest {

    @Test
    fun flattensTreeDepthFirstWithIndentDepth() {
        val albums = listOf(
            Album(1, "全部赛事", parentId = null, sortOrder = 0),
            Album(2, "2026 上海", parentId = 1, sortOrder = 0),
            Album(3, "决赛", parentId = 2, sortOrder = 0),
            Album(4, "练习", parentId = null, sortOrder = 1)
        )

        val rows = AlbumTreeFlattener.flatten(albums)

        assertEquals(
            listOf("全部赛事", "2026 上海", "决赛", "练习"),
            rows.map { it.album.name }
        )
        assertEquals(listOf(0, 1, 2, 0), rows.map { it.depth })
    }

    @Test
    fun ignoresAlbumsWithMissingParent() {
        val albums = listOf(
            Album(1, "正常", parentId = null, sortOrder = 0),
            Album(2, "孤儿", parentId = 99, sortOrder = 0)
        )

        assertEquals(listOf("正常"), AlbumTreeFlattener.flatten(albums).map { it.album.name })
    }

    @Test
    fun subtreeIdsIncludesRootAndAllDescendants() {
        val albums = listOf(
            Album(1, "根", parentId = null, sortOrder = 0),
            Album(2, "子", parentId = 1, sortOrder = 0),
            Album(3, "孙", parentId = 2, sortOrder = 0),
            Album(4, "旁支", parentId = null, sortOrder = 1)
        )

        assertEquals(setOf(1L, 2L, 3L), AlbumTreeFlattener.subtreeIds(albums, 1L))
        assertEquals(setOf(2L, 3L), AlbumTreeFlattener.subtreeIds(albums, 2L))
        assertEquals(setOf(4L), AlbumTreeFlattener.subtreeIds(albums, 4L))
    }
}
