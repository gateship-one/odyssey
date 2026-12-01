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

import androidx.core.util.Pair;

import org.gateshipone.odyssey.models.GenericModel;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class FilterTask<T extends GenericModel> {

    public interface SuccessCallback<T> {
        void onSuccess(final Pair<List<T>, String> result);
    }

    public interface FailureCallback {
        void onFailure();
    }

    public interface Filter<T> {
        boolean matchesFilter(final T elem, final String filterString);
    }

    private final Filter<T> mFilter;

    private final SuccessCallback<T> mSuccessCallback;

    private final FailureCallback mFailureCallback;

    private final WeakReference<List<T>> mModelDataRef;

    private final ReentrantReadWriteLock.ReadLock mReadLock;

    private final AtomicBoolean mCancelled = new AtomicBoolean(false);

    private Future<?> mFuture;

    public FilterTask(final List<T> modelData, final ReentrantReadWriteLock.ReadLock readLock, final Filter<T> filter, final SuccessCallback<T> successCallback, final FailureCallback failureCallback) {
        mModelDataRef = new WeakReference<>(modelData);
        mFilter = filter;
        mSuccessCallback = successCallback;
        mFailureCallback = failureCallback;
        mReadLock = readLock;
    }

    public void execute(final String filterString) {
        mFuture = OdysseyExecutors.submitSerial(() -> {
            if (mCancelled.get()) {
                OdysseyExecutors.runOnMainThread(mFailureCallback::onFailure);
                return;
            }

            final List<T> resultList = new ArrayList<>();
            final List<T> modelData = mModelDataRef.get();
            if (modelData != null) {
                mReadLock.lock();
                try {
                    for (T elem : modelData) {
                        // Check if task was cancelled from the outside.
                        if (mCancelled.get()) {
                            resultList.clear();
                            break;
                        }
                        if (mFilter.matchesFilter(elem, filterString)) {
                            resultList.add(elem);
                        }
                    }
                } finally {
                    mReadLock.unlock();
                }
            }

            final Pair<List<T>, String> result = new Pair<>(resultList, filterString);
            OdysseyExecutors.runOnMainThread(() -> {
                if (!mCancelled.get()) {
                    mSuccessCallback.onSuccess(result);
                } else {
                    mFailureCallback.onFailure();
                }
            });
        });
    }

    public void cancel() {
        if (mCancelled.compareAndSet(false, true)) {
            if (mFuture != null && mFuture.cancel(false)) {
                OdysseyExecutors.runOnMainThread(mFailureCallback::onFailure);
            }
        }
    }
}
