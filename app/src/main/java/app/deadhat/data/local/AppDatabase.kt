package app.deadhat.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room.databaseBuilder
import androidx.room.RoomDatabase
import app.deadhat.data.local.dao.CacheDao
import app.deadhat.data.local.dao.DownloadCollectionDao
import app.deadhat.data.local.dao.DownloadDao
import app.deadhat.data.local.dao.HomeFeedCacheDao
import app.deadhat.data.local.dao.MusicGraphDao
import app.deadhat.data.local.dao.NoteDao
import app.deadhat.data.local.dao.NotificationDao
import app.deadhat.data.local.dao.PlaylistDao
import app.deadhat.data.local.dao.RecognitionHistoryDao
import app.deadhat.data.local.dao.SubscriptionGroupDao
import app.deadhat.data.local.dao.SyncLogDao
import app.deadhat.data.local.dao.SyncPeerDao
import app.deadhat.data.local.dao.VideoDao
import app.deadhat.data.local.dao.WatchHistoryDao
import app.deadhat.data.local.entity.DownloadCollectionEntity
import app.deadhat.data.local.entity.DownloadCollectionItemEntity
import app.deadhat.data.local.entity.DownloadEntity
import app.deadhat.data.local.entity.DownloadItemEntity
import app.deadhat.data.local.entity.HomeFeedCacheEntity
import app.deadhat.data.local.entity.MusicGraphAlbumEntity
import app.deadhat.data.local.entity.MusicGraphArtistEntity
import app.deadhat.data.local.entity.MusicGraphEdgeEntity
import app.deadhat.data.local.entity.MusicGraphPlaylistEntity
import app.deadhat.data.local.entity.MusicGraphTrackEntity
import app.deadhat.data.local.entity.MusicHomeCacheEntity
import app.deadhat.data.local.entity.MusicHomeChipEntity
import app.deadhat.data.local.entity.NoteEntity
import app.deadhat.data.local.entity.NotificationEntity
import app.deadhat.data.local.entity.PlaylistEntity
import app.deadhat.data.local.entity.PlaylistVideoCrossRef
import app.deadhat.data.local.entity.RecognitionHistoryEntity
import app.deadhat.data.local.entity.SubscriptionFeedEntity
import app.deadhat.data.local.entity.SubscriptionGroupEntity
import app.deadhat.data.local.entity.SyncLogEntity
import app.deadhat.data.local.entity.SyncPeerEntity
import app.deadhat.data.local.entity.VideoEntity
import app.deadhat.data.local.entity.WatchHistoryEntity
import app.deadhat.data.local.migrations.MIGRATIONS
import app.deadhat.data.local.migrations.Migration24To25

@Database(
    entities = [
        VideoEntity::class,
        PlaylistEntity::class,
        PlaylistVideoCrossRef::class,
        NotificationEntity::class,
        SubscriptionFeedEntity::class,
        MusicHomeCacheEntity::class,
        MusicHomeChipEntity::class,
        DownloadEntity::class,
        DownloadItemEntity::class,
        WatchHistoryEntity::class,
        HomeFeedCacheEntity::class,
        SubscriptionGroupEntity::class,
        RecognitionHistoryEntity::class,
        SyncLogEntity::class,
        SyncPeerEntity::class,
        MusicGraphTrackEntity::class,
        MusicGraphArtistEntity::class,
        MusicGraphAlbumEntity::class,
        MusicGraphPlaylistEntity::class,
        MusicGraphEdgeEntity::class,
        NoteEntity::class,
        DownloadCollectionEntity::class,
        DownloadCollectionItemEntity::class,
    ],
    autoMigrations = [
        AutoMigration(from = 24, to = 25, spec = Migration24To25::class),
        AutoMigration(from = 25, to = 26),
        AutoMigration(from = 26, to = 27),
        AutoMigration(from = 27, to = 28),
        AutoMigration(from = 28, to = 29),
        AutoMigration(from = 29, to = 30),
        AutoMigration(from = 30, to = 31),
        AutoMigration(from = 31, to = 32),
        AutoMigration(from = 32, to = 33),
    ],
    version = 33,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao

    abstract fun playlistDao(): PlaylistDao

    abstract fun notificationDao(): NotificationDao

    abstract fun noteDao(): NoteDao

    abstract fun cacheDao(): CacheDao

    abstract fun downloadDao(): DownloadDao

    abstract fun downloadCollectionDao(): DownloadCollectionDao

    abstract fun watchHistoryDao(): WatchHistoryDao

    abstract fun homeFeedCacheDao(): HomeFeedCacheDao

    abstract fun subscriptionGroupDao(): SubscriptionGroupDao

    abstract fun recognitionHistoryDao(): RecognitionHistoryDao

    abstract fun syncLogDao(): SyncLogDao

    abstract fun syncPeerDao(): SyncPeerDao

    abstract fun musicGraphDao(): MusicGraphDao

    companion object {
        @Volatile
        @Suppress("ktlint:standard:property-naming")
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                val instance =
                    databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "flow_database",
                    ).addMigrations(*MIGRATIONS)
                        .fallbackToDestructiveMigration(false)
                        .build()
                INSTANCE = instance
                instance
            }
    }
}
