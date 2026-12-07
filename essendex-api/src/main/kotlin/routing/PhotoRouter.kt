package dev.holewinski.essendex.routing

import dev.holewinski.essendex.EssendexAuthSchemes
import dev.holewinski.essendex.EssendexUser
import dev.holewinski.essendex.NotFound
import dev.holewinski.essendex.Unauthenticated
import dev.holewinski.essendex.db.findPhoto
import dev.holewinski.essendex.db.insertPhoto
import dev.holewinski.essendex.db.query
import dev.holewinski.essendex.db.resolveId
import dev.holewinski.essendex.param
import dev.holewinski.essendex.storage.PhotoStore
import io.ktor.http.CacheControl
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.MultiPartData
import io.ktor.http.content.PartData
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.auth.authenticateWith
import io.ktor.server.auth.principal
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receiveMultipart
import io.ktor.server.response.cacheControl
import io.ktor.server.response.respond
import io.ktor.server.response.respondBytes
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingContext
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.utils.io.ExperimentalKtorApi
import io.ktor.utils.io.toByteArray
import kotlinx.serialization.Serializable
import org.koin.ktor.ext.inject
import java.util.UUID

private const val MAX_PHOTO_BYTES = 20L * 1024 * 1024
private val acceptedTypes = setOf(ContentType.Image.JPEG, ContentType.Image.PNG, ContentType("image", "heic"))

@Serializable
data class PhotoCreated(
    val id: String,
)

private data class Upload(
    val bytes: ByteArray,
    val contentType: ContentType,
)

private tailrec suspend fun MultiPartData.readFile(name: String): Upload? {
    val part = readPart() ?: return null
    val upload =
        (part as? PartData.FileItem)
            ?.takeIf { it.name == name }
            ?.let { Upload(it.provider().toByteArray(), it.contentType ?: ContentType.Application.OctetStream) }
    part.release()
    return upload ?: readFile(name)
}

private suspend fun RoutingContext.ownerId(): UUID = call.principal<EssendexUser>()?.resolveId() ?: throw Unauthenticated()

private fun RoutingContext.photoId(): UUID = runCatching { UUID.fromString(param("id")) }.getOrElse { throw NotFound("Photo") }

@OptIn(ExperimentalKtorApi::class)
fun Route.photoRouter() {
    val auth by inject<EssendexAuthSchemes>()
    val photos by inject<PhotoStore>()

    authenticateWith(auth.user) {
        route("/photos") {
            install(ContentNegotiation) { json() }

            post {
                val owner = ownerId()
                val upload =
                    call.receiveMultipart(formFieldLimit = MAX_PHOTO_BYTES).readFile("photo")
                        ?: throw BadRequestException("Expected a multipart file part named 'photo'")

                if (acceptedTypes.none { upload.contentType.match(it) }) {
                    throw BadRequestException("Unsupported image type ${upload.contentType}")
                }

                val key = "photos/$owner/${UUID.randomUUID()}"
                photos.put(key, upload.bytes, upload.contentType.toString())
                val id = query { insertPhoto(owner, key, upload.contentType.toString(), upload.bytes.size.toLong()) }

                call.respond(HttpStatusCode.Created, PhotoCreated(id.toString()))
            }

            get("/{id}") {
                val owner = ownerId()
                val photo = query { findPhoto(owner, photoId()) } ?: throw NotFound("Photo")
                val bytes = photos.get(photo.objectKey) ?: throw NotFound("Photo")

                call.response.cacheControl(CacheControl.MaxAge(maxAgeSeconds = 31_536_000, visibility = CacheControl.Visibility.Private))
                call.respondBytes(bytes, ContentType.parse(photo.contentType))
            }
        }
    }
}
