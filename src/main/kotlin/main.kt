import kotlin.Int
class PostNotFoundException(message: String) : RuntimeException(message)
class CommentNotFoundException(message: String) : RuntimeException(message)
class DuplicateReportException(message: String) : RuntimeException(message)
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
data class Comment(
    val id: Int = 0,
    val fromId: Int = 0,
    val date: Int = 0,
    val text: String? = null,
    val donut: Donut = Donut(),
    val replyToUser: Int? = null,
    val replyToComment: Int? = null,
    val attachments: List<Attachment> = emptyList(),
    val parentsStack: List<Int>? = null,
    val thread: Thread = Thread()
)
data class Thread(
    val count: Int = 0,
    val items: List<Comment>? = null,
    val canPost: Boolean = false,
    val showReplyButton: Boolean = false,
    val groupsCanPost: Boolean = false,
)
data class Donut(
    val isDonut: Boolean = false,
    val placeholder: String? =null,
)
data class CommentReport(
    val id: Int = 0,
    val commentId: Int = 0,
    val reporterId: Int = 0,
    val reason: Int = 0,
    val timestamp: Long = 0L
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
    private val comments = mutableListOf<Comment>()
    private val reports = mutableListOf<CommentReport>()
    private var count = 1
    private var commentCount = 1
    private var reportCount = 1

    private const val MIN_REASON = 0
    private const val MAX_REASON = 5

    fun reportComment(commentId: Int, reporterId: Int, reason: Int): CommentReport {
        require(reporterId > 0) { "reporterId должен быть > 0, получено: $reporterId" }
        require(reason in MIN_REASON..MAX_REASON) {
            "reason должен быть в диапазоне $MIN_REASON..$MAX_REASON, получено: $reason"
        }

        if (comments.none { it.id == commentId }) {
            throw CommentNotFoundException("Комментарий с id=$commentId не найден")
        }

        if (reports.any { it.commentId == commentId && it.reporterId == reporterId }) {
            throw DuplicateReportException(
                "Пользователь $reporterId уже жаловался на комментарий $commentId"
            )
        }

        val report = CommentReport(
            id = reportCount++,
            commentId = commentId,
            reporterId = reporterId,
            reason = reason,
            timestamp = System.currentTimeMillis()
        )
        reports.add(report)
        return report
    }

    fun getReports(): List<CommentReport> = reports.toList()

    fun createComment(postId: Int, comment: Comment): Comment {
        if (posts.none { it.id == postId }) {
            throw PostNotFoundException("Пост с id=$postId не найден")
        }
        val addedComment = comment.copy(id = commentCount++)
        comments.add(addedComment)
        return addedComment
    }

    fun add(post: Post): Post {
        val addedPost = post.copy(id = count++)
        posts.add(addedPost)
        return addedPost
    }

    fun update(post: Post): Boolean {
        val index = posts.indexOfFirst { it.id == post.id }
        if (index == -1) return false
        posts[index] = post
        return true
    }

    fun clear() {
        posts.clear()
        comments.clear()
        reports.clear()
        count = 1
        commentCount = 1
        reportCount = 1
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

    val comment = Comment(
        fromId = 1,
        text = "Прекрасный пост!",
    )
    val created = WallService.createComment(addedPost.id, comment)
    println("Создан комментарий: id=${created.id}, текст='${created.text}'")

    try {
        WallService.createComment(100, Comment(text = "Комментарий в пустоту"))
    } catch (e: PostNotFoundException) {
        println("Ошибка: ${e.message}")
    }

    println("\n=== Репорты на комментарий ===")

    val report = WallService.reportComment(
        commentId = created.id,
        reporterId = 42,
        reason = 1 // спам
    )
    println("Создан репорт: id=${report.id}, commentId=${report.commentId}, " +
            "reporterId=${report.reporterId}, reason=${report.reason}")

    val secondReport = WallService.reportComment(created.id, reporterId = 43, reason = 2)
    println("Создан второй репорт: id=${secondReport.id}, reporterId=${secondReport.reporterId}")

    println("Всего репортов в хранилище: ${WallService.getReports().size}")

    try {
        WallService.reportComment(commentId = 9999, reporterId = 42, reason = 1)
    } catch (e: CommentNotFoundException) {
        println("Ошибка: ${e.message}")
    }

    try {
        WallService.reportComment(commentId = created.id, reporterId = 42, reason = 3)
    } catch (e: DuplicateReportException) {
        println("Ошибка: ${e.message}")
    }

    try {
        WallService.reportComment(commentId = created.id, reporterId = 44, reason = 99)
    } catch (e: IllegalArgumentException) {
        println("Ошибка валидации: ${e.message}")
    }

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
    println("\nПост с вложениями, id = ${addedWithAttachments.id}, вложений = ${addedWithAttachments.attachments.size}")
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