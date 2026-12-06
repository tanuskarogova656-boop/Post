import org.junit.Test
import org.junit.Assert.*
import org.junit.Before

class WallServiceTest {

    @Before
    fun clearBeforeTest() {
        WallService.clear()
    }
    @Test(expected = PostNotFoundException::class)
    fun shouldThrow() {
        WallService.createComment(9999, Comment(text = "В пустоту"))
    }
    @Test
    fun `should add comment to existing post`() {
        val post = WallService.add(Post(text = "Тестовый пост"))
        val comment = Comment(fromId = 12, text = "Первый!")
        val addedComment = WallService.createComment(post.id, comment)
        assertTrue("У комментария должен быть присвоен id > 0", addedComment.id > 0)
        assertEquals("Первый!", addedComment.text)
        assertEquals(12, addedComment.fromId)
        val secondComment = WallService.createComment(post.id, Comment(text = "Второй"))
        assertEquals(addedComment.id + 1, secondComment.id)
    }

    @Test
    fun add() {
        val post = Post(text = "Тестовый пост")
        val addedPost = WallService.add(post)
        assertNotEquals(0, addedPost.id)
    }

    @Test
    fun updateReturnsTrue() {
        val post = Post(text = "Тестовый пост")
        val addedPost = WallService.add(post)
        val updatedPost = addedPost.copy(text = "Обновленный пост")
        val result = WallService.update(updatedPost)

        assertTrue(result)
    }

    @Test
    fun updateReturnsFalse() {
        val fakePost = Post(99, text = "Тестовый пост-несуществующий")
        val result = WallService.update(fakePost)

        assertFalse(result)
    }
    @Test
    fun nullableFieldsDefaultToNull() {
        val post = Post()
        assertNull(post.text)
        assertNull(post.copyright)
        assertNull(post.original)
    }

    @Test
    fun addPreservesNullText() {
        val post = Post()
        val added = WallService.add(post)
        assertNull(added.text)
    }

    @Test
    fun updateWithNullTextWorks() {
        val added = WallService.add(Post(text = "Был текст"))
        val updated = added.copy(text = null)
        assertTrue(WallService.update(updated))
    }
}