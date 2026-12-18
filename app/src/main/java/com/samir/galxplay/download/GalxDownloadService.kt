package com.samir.galxplay.download

import android.app.Notification
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.scheduler.Scheduler
import com.samir.galxplay.R

@OptIn(UnstableApi::class)
class GalxDownloadService : DownloadService(
    FOREGROUND_NOTIFICATION_ID,
    DEFAULT_FOREGROUND_NOTIFICATION_UPDATE_INTERVAL,
    CHANNEL_ID,
    R.string.galx_download_channel_name,
    0
) {

    private val notificationHelper: DownloadNotificationHelper by lazy {
        DownloadNotificationHelper(this, CHANNEL_ID)
    }

    override fun getDownloadManager(): DownloadManager {
        return GalxDownloadEngine.getInstance(this).downloadManager
    }

    override fun getScheduler(): Scheduler? = null

    override fun getForegroundNotification(
        downloads: MutableList<Download>,
        notMetRequirements: Int
    ): Notification {
        val activeCount = downloads.count {
            it.state == Download.STATE_DOWNLOADING || it.state == Download.STATE_QUEUED
        }
        val title = if (activeCount > 0) {
            "Downloading $activeCount item${if (activeCount > 1) "s" else ""}..."
        } else {
            "GalxPlay Downloads"
        }
        return notificationHelper.buildProgressNotification(
            this,
            R.mipmap.ic_launcher,
            null,
            title,
            downloads,
            notMetRequirements
        )
    }

    companion object {
        private const val CHANNEL_ID = "galx_downloads_channel"
        private const val FOREGROUND_NOTIFICATION_ID = 4041
    }
}
