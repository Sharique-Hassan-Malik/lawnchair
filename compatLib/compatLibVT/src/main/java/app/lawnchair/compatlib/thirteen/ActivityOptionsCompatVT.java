package app.lawnchair.compatlib.thirteen;

import android.app.ActivityOptions;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.view.RemoteAnimationAdapter;
import android.window.RemoteTransition;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import app.lawnchair.compatlib.twelve.ActivityOptionsCompatVS;

@RequiresApi(33)
public class ActivityOptionsCompatVT extends ActivityOptionsCompatVS {

    private static final String START_TASKS_FROM_RECENTS =
            "android.permission.START_TASKS_FROM_RECENTS";

    @NonNull
    @Override
    public ActivityOptions makeRemoteAnimation(
            @Nullable RemoteAnimationAdapter remoteAnimationAdapter,
            @Nullable Object remoteTransition,
            @Nullable String debugName) {
        return ActivityOptions.makeRemoteAnimation(
                remoteAnimationAdapter, (RemoteTransition) remoteTransition);
    }

    @NonNull
    @Override
    public ActivityOptions makeCustomAnimation(
            @NonNull Context context,
            int enterResId,
            int exitResId,
            @NonNull Handler callbackHandler,
            Runnable callback,
            Runnable finishedListener) {
        // Only the recents provider may override the animation of a task. For others, the system
        // refuses to start the activity.
        if (context.checkSelfPermission(START_TASKS_FROM_RECENTS)
                != PackageManager.PERMISSION_GRANTED) {
            return ActivityOptions.makeCustomAnimation(
                    context,
                    enterResId,
                    exitResId,
                    0,
                    callbackHandler,
                    elapsedRealTime -> {
                        if (callback != null) {
                            callback.run();
                        }
                    },
                    elapsedRealTime -> {
                        if (finishedListener != null) {
                            finishedListener.run();
                        }
                    });
        }
        return ActivityOptions.makeCustomTaskAnimation(
                context,
                enterResId,
                exitResId,
                callbackHandler,
                elapsedRealTime -> {
                    if (callback != null) {
                        callbackHandler.post(callback);
                    }
                },
                null /* finishedListener */);
    }
}
