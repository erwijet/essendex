package dev.holewinski.essendex.storage

import aws.sdk.kotlin.runtime.auth.credentials.StaticCredentialsProvider
import aws.sdk.kotlin.services.s3.S3Client
import aws.sdk.kotlin.services.s3.model.DeleteObjectRequest
import aws.sdk.kotlin.services.s3.model.GetObjectRequest
import aws.sdk.kotlin.services.s3.model.NoSuchKey
import aws.sdk.kotlin.services.s3.model.PutObjectRequest
import aws.smithy.kotlin.runtime.client.config.RequestHttpChecksumConfig
import aws.smithy.kotlin.runtime.client.config.ResponseHttpChecksumConfig
import aws.smithy.kotlin.runtime.content.ByteStream
import aws.smithy.kotlin.runtime.content.toByteArray
import aws.smithy.kotlin.runtime.net.url.Url
import dev.holewinski.essendex.BucketSettings

interface PhotoStore {
    suspend fun put(
        key: String,
        bytes: ByteArray,
        contentType: String,
    )

    suspend fun get(key: String): ByteArray?

    suspend fun delete(key: String)
}

fun s3Client(settings: BucketSettings) =
    S3Client {
        region = settings.region
        endpointUrl = Url.parse(settings.endpoint)
        forcePathStyle = true
        requestChecksumCalculation = RequestHttpChecksumConfig.WHEN_REQUIRED
        responseChecksumValidation = ResponseHttpChecksumConfig.WHEN_REQUIRED
        credentialsProvider =
            StaticCredentialsProvider {
                accessKeyId = settings.accessKeyId
                secretAccessKey = settings.secretAccessKey
            }
    }

class S3PhotoStore(
    private val s3: S3Client,
    private val bucket: String,
) : PhotoStore {
    override suspend fun put(
        key: String,
        bytes: ByteArray,
        contentType: String,
    ) {
        s3.putObject(
            PutObjectRequest {
                this.bucket = this@S3PhotoStore.bucket
                this.key = key
                this.contentType = contentType
                body = ByteStream.fromBytes(bytes)
            },
        )
    }

    override suspend fun get(key: String): ByteArray? =
        try {
            s3.getObject(
                GetObjectRequest {
                    this.bucket = this@S3PhotoStore.bucket
                    this.key = key
                },
            ) { it.body?.toByteArray() }
        } catch (_: NoSuchKey) {
            null
        }

    override suspend fun delete(key: String) {
        s3.deleteObject(
            DeleteObjectRequest {
                this.bucket = this@S3PhotoStore.bucket
                this.key = key
            },
        )
    }
}
