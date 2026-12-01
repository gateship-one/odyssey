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

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class NetworkUtils {

    /**
     * Checks the current network state if an artwork download is allowed.
     *
     * @param context     The current context to resolve the network state
     * @param onlyUseWifi Flag if only a wifi connection is a valid network state
     * @return true if a download is allowed else false
     */
    public static boolean isDownloadAllowed(final Context context, final boolean onlyUseWifi) {
        final ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) {
            return false;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            final Network activeNetwork = cm.getActiveNetwork();

            if (activeNetwork != null) {
                final NetworkCapabilities networkCapabilities = cm.getNetworkCapabilities(activeNetwork);

                if (networkCapabilities != null) {
                    final boolean isWifi = networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);

                    return !(onlyUseWifi && !isWifi);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return isDownloadAllowedLegacy(cm, onlyUseWifi);
        }
    }

    /**
     * Legacy fallback for API levels 21–22 where {@link ConnectivityManager#getActiveNetwork()}
     * is unavailable.
     */
    @SuppressWarnings("deprecation")
    private static boolean isDownloadAllowedLegacy(@NonNull final ConnectivityManager cm, final boolean onlyUseWifi) {
        final NetworkInfo networkInfo = cm.getActiveNetworkInfo();

        if (networkInfo != null) {
            final boolean isWifi = networkInfo.getType() == ConnectivityManager.TYPE_WIFI || networkInfo.getType() == ConnectivityManager.TYPE_ETHERNET;

            return !(onlyUseWifi && !isWifi);
        } else {
            return false;
        }
    }

    /**
     * Registers a {@link ConnectivityManager.NetworkCallback} that invokes {@code onNetworkChanged}
     * on the main thread whenever network connectivity or capabilities change.
     */
    @Nullable
    public static ConnectivityManager.NetworkCallback registerNetworkCallback(
            @NonNull final Context context,
            @NonNull final Runnable onNetworkChanged) {
        final ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return null;
        }

        final ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onLost(@NonNull Network network) {
                OdysseyExecutors.runOnMainThread(onNetworkChanged);
            }

            @Override
            public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities networkCapabilities) {
                OdysseyExecutors.runOnMainThread(onNetworkChanged);
            }
        };

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            cm.registerDefaultNetworkCallback(callback);
        } else {
            final NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();
            cm.registerNetworkCallback(request, callback);
        }
        return callback;
    }

    /**
     * Safely unregisters a previously registered {@link ConnectivityManager.NetworkCallback}.
     */
    public static void unregisterNetworkCallback(
            @NonNull final Context context,
            @Nullable final ConnectivityManager.NetworkCallback callback) {
        if (callback == null) {
            return;
        }
        final ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            try {
                cm.unregisterNetworkCallback(callback);
            } catch (IllegalArgumentException ignored) {
                // Callback was already unregistered
            }
        }
    }
}
