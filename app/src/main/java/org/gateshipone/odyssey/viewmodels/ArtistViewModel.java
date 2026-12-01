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

package org.gateshipone.odyssey.viewmodels;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import org.gateshipone.odyssey.R;
import org.gateshipone.odyssey.models.ArtistModel;
import org.gateshipone.odyssey.utils.MusicLibraryHelper;

import java.util.List;

public class ArtistViewModel extends GenericViewModel<ArtistModel> {

    private ArtistViewModel(@NonNull final Application application) {
        super(application);
    }

    @Override
    List<ArtistModel> loadDataInBackground() {
        final Application application = getApplication();

        final SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(application);
        final boolean showAlbumArtistsOnly = sharedPref.getBoolean(
                application.getString(R.string.pref_album_artists_only_key),
                application.getResources().getBoolean(R.bool.pref_album_artists_only_default)
        );

        return MusicLibraryHelper.getAllArtists(showAlbumArtistsOnly, application);
    }

    public static class ArtistViewModelFactory implements ViewModelProvider.Factory {

        private final Application mApplication;

        public ArtistViewModelFactory(final Application application) {
            mApplication = application;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new ArtistViewModel(mApplication);
        }
    }
}
