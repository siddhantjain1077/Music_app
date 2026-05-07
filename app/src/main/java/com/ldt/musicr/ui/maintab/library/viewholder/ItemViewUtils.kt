package com.ldt.musicr.ui.maintab.library.viewholder

import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.ldt.musicr.common.MediaManager
import com.ldt.musicr.contract.AbsMediaAdapter
import com.ldt.musicr.contract.AbsSongAdapter
import com.ldt.musicr.helper.menu.SongMenuHelper
import com.ldt.musicr.helper.songpreview.SongPreviewController
import com.ldt.musicr.interactors.postDelayedOnUiThread
import com.ldt.musicr.model.Media
import com.ldt.musicr.model.Song
import com.ldt.musicr.service.MusicPlayerRemote
import com.ldt.musicr.ui.bottomsheet.OptionBottomSheet
import com.ldt.musicr.utils.KeyboardUtils
import com.ldt.musicr.utils.Utils

object ItemViewUtils {
    private val mOptionRes = SongMenuHelper.SONG_OPTION

    fun selectOptionByMediaType(media: Media?): IntArray? {
        return when(media) {
            is Song -> {
                if(SongPreviewController.getInstance().isPlayingPreview) SongMenuHelper.SONG_OPTION_STOP_PREVIEW else SongMenuHelper.SONG_OPTION
            }
            else -> null
        }
    }
    fun handleMenuClickOnNormalSongItem(viewHolder: RecyclerView.ViewHolder, song: Song?, position: Int) {
        song ?: return
        val options = selectOptionByMediaType(song) ?: run {
            Utils.showGeneralErrorToast()
            return
        }
        KeyboardUtils.hideSoftInput(viewHolder.itemView)
        OptionBottomSheet
            .newInstance(options, song)
            .show((viewHolder.itemView.context as AppCompatActivity).supportFragmentManager, "song_popup_menu")
    }

    fun processPlayAll(songs: List<Song>, startPosition: Int, playNow: Boolean, viewHolder: RecyclerView.ViewHolder) {
        postDelayedOnUiThread(100) {
            MusicPlayerRemote.openQueue(songs, startPosition, playNow)
            notifyPlayingStateForLegacyAdapter(startPosition, viewHolder)
        }

    }

    private fun notifyPlayingStateForLegacyAdapter(startPosition: Int, viewHolder: RecyclerView.ViewHolder) {
        postDelayedOnUiThread(50) {

            (viewHolder.bindingAdapter as? AbsSongAdapter)?.apply {
                notifyItemChanged(getMediaHolderPosition(mMediaPlayDataItem), AbsMediaAdapter.PLAY_STATE_CHANGED)
                notifyItemChanged(getMediaHolderPosition(startPosition), AbsMediaAdapter.PLAY_STATE_CHANGED)
                mMediaPlayDataItem = startPosition
            }
        }
    }




    fun previewSongsAndStopCurrent(song: Song) {
        SongPreviewController.getInstance().previewSongsAndStopCurrent(song)
    }




    fun previewSongsOrStopCurrent(song: Song) {
        SongPreviewController.getInstance().apply {
            if(isPlayingPreview && isPreviewingSong(song)) {
                cancelPreview()
            } else {
                previewSongs(song)
            }
        }
    }




    fun playPlaylist(playlistId: Int, firstSongId: Int? = null, shuffle: Boolean = true): Boolean {
        val playlist = MediaManager.getPlaylist(playlistId) ?: return false
        val songs = mutableListOf<Song>()
        var firstSongIndex = -1

        playlist.songs.forEachIndexed { index, id ->
            MediaManager.getSong(id)?.apply {
                if(id == firstSongId) {
                    firstSongIndex = index
                }
                songs.add(this)
            }
        }


        if(firstSongId != null && firstSongIndex == -1) return false
        MusicPlayerRemote.openQueue(songs, firstSongIndex, true)
        return false
    }
}