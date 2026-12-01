/*
 * Copyright (C) 2026 Team Gateship-One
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

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Shared thread pools and main-thread dispatcher for asynchronous background work.
 */
public final class OdysseyExecutors {

    private static final int IO_THREAD_COUNT = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors()));

    private static final ExecutorService IO_EXECUTOR = Executors.newFixedThreadPool(
            IO_THREAD_COUNT,
            createThreadFactory("odyssey-io")
    );

    private static final ExecutorService SERIAL_EXECUTOR = Executors.newSingleThreadExecutor(
            createThreadFactory("odyssey-serial")
    );

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private OdysseyExecutors() {
    }

    @NonNull
    public static Future<?> submitIo(@NonNull final Runnable task) {
        return IO_EXECUTOR.submit(task);
    }

    @NonNull
    public static Future<?> submitSerial(@NonNull final Runnable task) {
        return SERIAL_EXECUTOR.submit(task);
    }

    public static void runOnMainThread(@NonNull final Runnable task) {
        MAIN_HANDLER.post(task);
    }

    private static ThreadFactory createThreadFactory(@NonNull final String prefix) {
        final AtomicInteger threadNumber = new AtomicInteger(1);
        return runnable -> {
            final Thread thread = new Thread(runnable, prefix + "-" + threadNumber.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        };
    }
}
