import org.junit.Test
import org.junit.Assert.*
import org.junit.Before

class WallServiceTest {

    @Before // В JUnit 4 это просто @Before, а не @BeforeEach
    fun clearBeforeTest() {
        WallService.clear()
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