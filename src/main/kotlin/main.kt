data class Post(
    val id: Int = 0,
    val ownerId: Int = 0,
    val fromId: Int = 0,
    val date: Int = 0,
    val text: String? = null,
    val copyright: String? = null,
    val canPin: Boolean = false,
    val canDelete: Boolean = false,
    val canEdit: Boolean = false,
    val likes: Likes = Likes(),
    val attachments: List<Attachment> = emptyList(),
    val original: Post? = null,
)

data class Likes(
    val count: Int = 0,
    val userLikes: Boolean = false,
    val canLike: Boolean = false,
    val canPublish: Boolean = false
)
sealed class Attachment(val type: String)

data class PhotoAttachment(
    val photo: Photo
) : Attachment(type = "photo")

data class VideoAttachment(
    val video: Video
) : Attachment(type = "video")

data class AudioAttachment(
    val audio: Audio
) : Attachment(type = "audio")

data class DocumentAttachment(
    val document: Document
) : Attachment(type = "doc")

data class LinkAttachment(
    val link: Link
) : Attachment(type = "link")

data class Photo(
    val id: Int = 0,
    val ownerId: Int = 0,
    val photo130: String? = null,
    val photo604: String? = null
)

data class Video(
    val id: Int = 0,
    val ownerId: Int = 0,
    val title: String = "",
    val duration: Int = 0
)

data class Audio(
    val id: Int = 0,
    val ownerId: Int = 0,
    val artist: String = "",
    val title: String = "",
    val duration: Int = 0
)

data class Document(
    val id: Int = 0,
    val ownerId: Int = 0,
    val title: String = "",
    val size: Int = 0,
    val ext: String = ""
)

data class Link(
    val url: String = "",
    val title: String = "",
    val caption: String? = null
)

object WallService {
    private val posts = mutableListOf<Post>()
    private var count = 1
    fun add(post: Post): Post {
        val addedPost = post.copy(id = count++)
        posts.add(addedPost)
        return addedPost
    }

    fun update(post: Post): Boolean {
        val index = posts.indexOfFirst { it.id == post.id }

        if (index == -1) {
            return false
        }
        posts[index] = post
        return true
    }
    fun clear() {
        posts.clear()
        count = 1
    }
}

fun main() {
    val post = Post(text = "Hello  World!", likes = Likes(10, true, true, true))
    val addedPost = WallService.add(post)
    println("До обновления: ${addedPost.text}")

    val updatedPost = Post(addedPost.id, text = "Hello Tanya!")
    val result = WallService.update(updatedPost)
    println("Пост обновлён: $result")
    println("Новый текст: ${updatedPost.text}")
    println("Лайков: ${addedPost.likes.count}")

    val postWithAttachment = Post(
        text = "Пост с вложениями",
        attachments = listOf(
            PhotoAttachment(Photo(id = 1, ownerId = 1, photo604 = "https://vk.com/photo.jpg")),
            VideoAttachment(Video(id = 2, ownerId = 1, title = "Funny Video", duration = 30)),
            AudioAttachment(Audio(id = 3, ownerId = 1, artist = "Artist", title = "Song")),
            DocumentAttachment(Document(id = 4, ownerId = 1, title = "doc.pdf", ext = "pdf")),
            LinkAttachment(Link(url = "https://kotlinlang.org", title = "Kotlin"))
        )
    )
    val addedWithAttachments = WallService.add(postWithAttachment)
    println("\nПост с вложениями, id = ${addedWithAttachments.id}, вложений: ${addedWithAttachments.attachments.size}")
    println("\nОбработка вложений через when (без else):")
    addedWithAttachments.attachments.forEach { attachment ->
        when (attachment) {
            is PhotoAttachment -> println("Фото: ${attachment.photo.photo604}")
            is VideoAttachment -> println("Видео: ${attachment.video.title}, ${attachment.video.duration}s")
            is AudioAttachment -> println("Аудио: ${attachment.audio.artist} — ${attachment.audio.title}")
            is DocumentAttachment -> println("Документ: ${attachment.document.title}")
            is LinkAttachment -> println("Ссылка: ${attachment.link.title} (${attachment.link.url})")
        }
    }
}