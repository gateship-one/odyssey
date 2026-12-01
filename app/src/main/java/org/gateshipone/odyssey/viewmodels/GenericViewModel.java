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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import org.gateshipone.odyssey.models.GenericModel;
import org.gateshipone.odyssey.utils.OdysseyExecutors;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

public abstract class GenericViewModel<T extends GenericModel> extends AndroidViewModel {

    private final MutableLiveData<List<T>> mData;

    private Future<?> mLoadFuture;

    private final AtomicLong mLoadGeneration = new AtomicLong();

    @Nullable
    abstract List<T> loadDataInBackground();

    GenericViewModel(@NonNull final Application application) {
        super(application);

        mData = new MutableLiveData<>();
    }

    public LiveData<List<T>> getData() {
        return mData;
    }

    public void reloadData() {
        cancelPendingLoad();
        final long generation = mLoadGeneration.incrementAndGet();
        mLoadFuture = OdysseyExecutors.submitIo(() -> {
            final List<T> result = loadDataInBackground();
            if (mLoadGeneration.get() == generation && !Thread.currentThread().isInterrupted()) {
                mData.postValue(result);
            }
        });
    }

    public void clearData() {
        cancelPendingLoad();
        mLoadGeneration.incrementAndGet();
        mData.setValue(null);
    }

    @Override
    protected void onCleared() {
        cancelPendingLoad();
        mLoadGeneration.incrementAndGet();
        super.onCleared();
    }

    private void cancelPendingLoad() {
        if (mLoadFuture != null) {
            mLoadFuture.cancel(true);
            mLoadFuture = null;
        }
    }
}
