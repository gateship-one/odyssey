/*
 * Copyright (C) 2023 Team Gateship-One
 * (Hendrik Borghorst & Frederik Luetkes)
 *
 * The AUTHORS.md file contains a detailed contributors list:
 * <https://github.com/gateship-one/odyssey/blob/master/AUTHORS.md>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

package org.gateshipone.odyssey.utils;

import android.graphics.Bitmap;
import android.util.Pair;

import org.gateshipone.odyssey.adapter.ScrollSpeedAdapter;
import org.gateshipone.odyssey.artwork.ArtworkManager;
import org.gateshipone.odyssey.artwork.storage.ImageNotFoundException;
import org.gateshipone.odyssey.models.AlbumModel;
import org.gateshipone.odyssey.models.ArtistModel;
import org.gateshipone.odyssey.models.GenericModel;
import org.gateshipone.odyssey.models.TrackModel;
import org.gateshipone.odyssey.viewitems.CoverLoadable;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Loader class for covers
 */
public class AsyncLoader {

    private final AtomicBoolean mCancelled = new AtomicBoolean(false);

    private Future<?> mFuture;

    /**
     * Wrapper class for covers
     */
    public static class CoverViewHolder {
        public Pair<Integer, Integer> imageDimension;
        public CoverLoadable coverLoadable;
        public ArtworkManager artworkManager;
        public GenericModel modelItem;
        public ScrollSpeedAdapter mAdapter;
    }

    public void execute(final CoverViewHolder cover) {
        // Snapshot mutable holder fields on the calling thread to avoid races if the view is recycled.
        final Pair<Integer, Integer> imageDimension = cover.imageDimension;
        final CoverLoadable coverLoadable = cover.coverLoadable;
        final ArtworkManager artworkManager = cover.artworkManager;
        final GenericModel modelItem = cover.modelItem;
        final ScrollSpeedAdapter adapter = cover.mAdapter;

        mFuture = OdysseyExecutors.submitIo(() -> {
            if (mCancelled.get()) {
                return;
            }

            // Save the time when loading started for later duration calculation
            final long startTime = System.currentTimeMillis();
            final Bitmap image = loadBitmap(artworkManager, modelItem, imageDimension);

            if (mCancelled.get() || image == null) {
                return;
            }

            OdysseyExecutors.runOnMainThread(() -> {
                if (mCancelled.get()) {
                    return;
                }
                if (adapter != null) {
                    adapter.addImageLoadTime(System.currentTimeMillis() - startTime);
                }
                coverLoadable.setImage(image);
            });
        });
    }

    public void cancel() {
        mCancelled.set(true);
        if (mFuture != null) {
            mFuture.cancel(false);
        }
    }

    private Bitmap loadBitmap(final ArtworkManager artworkManager,
                              final GenericModel modelItem,
                              final Pair<Integer, Integer> imageDimension) {
        Bitmap image = null;
        // Check if model item is artist, album, or track
        if (modelItem instanceof ArtistModel artist) {
            try {
                // Check if image is available. If it is not yet fetched it will throw an exception
                // If it was already searched for and not found, this will be null.
                image = artworkManager.getImage(artist, imageDimension.first, imageDimension.second, false);
            } catch (ImageNotFoundException e) {
                // Check if fetching for this item is already ongoing
                if (!artist.getFetching()) {
                    // If not set it as ongoing and request the image fetch.
                    artworkManager.fetchImage(artist);
                    artist.setFetching(true);
                }
            }
        } else if (modelItem instanceof AlbumModel album) {
            try {
                // Check if image is available. If it is not yet fetched it will throw an exception.
                // If it was already searched for and not found, this will be null.
                image = artworkManager.getImage(album, imageDimension.first, imageDimension.second, false);
            } catch (ImageNotFoundException e) {
                // Check if fetching for this item is already ongoing
                if (!album.getFetching()) {
                    // If not set it as ongoing and request the image fetch.
                    artworkManager.fetchImage(album);
                    album.setFetching(true);
                }
            }
        } else if (modelItem instanceof TrackModel track) {
            try {
                // Check if image is available. If it is not yet fetched it will throw an exception.
                // If it was already searched for and not found, this will be null.
                image = artworkManager.getImage(track, imageDimension.first, imageDimension.second, false);
            } catch (ImageNotFoundException e) {
                // If not set it as ongoing and request the image fetch.
                artworkManager.fetchImage(track);
            }
        }
        return image;
    }
}