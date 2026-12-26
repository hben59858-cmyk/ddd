# Cast reads this class name from manifest metadata.
-keep,allowoptimization class dev.mome.nativeapp.MomeCastOptionsProvider {
    public <init>();
}

# WorkManager persists the worker class name across app updates.
-keep,allowoptimization class dev.mome.nativeapp.NativeDownloadWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

