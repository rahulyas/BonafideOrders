package com.bonafide.orders.data.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.bonafide.orders.domain.repository.SyncRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class SyncWorker_Factory {
  private final Provider<SyncRepository> syncProvider;

  public SyncWorker_Factory(Provider<SyncRepository> syncProvider) {
    this.syncProvider = syncProvider;
  }

  public SyncWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, syncProvider.get());
  }

  public static SyncWorker_Factory create(Provider<SyncRepository> syncProvider) {
    return new SyncWorker_Factory(syncProvider);
  }

  public static SyncWorker newInstance(Context context, WorkerParameters params,
      SyncRepository sync) {
    return new SyncWorker(context, params, sync);
  }
}
