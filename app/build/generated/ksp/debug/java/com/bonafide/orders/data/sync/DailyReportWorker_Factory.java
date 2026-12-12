package com.bonafide.orders.data.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.bonafide.orders.domain.repository.AuthRepository;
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
public final class DailyReportWorker_Factory {
  private final Provider<SyncRepository> syncProvider;

  private final Provider<AuthRepository> authProvider;

  public DailyReportWorker_Factory(Provider<SyncRepository> syncProvider,
      Provider<AuthRepository> authProvider) {
    this.syncProvider = syncProvider;
    this.authProvider = authProvider;
  }

  public DailyReportWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, syncProvider.get(), authProvider.get());
  }

  public static DailyReportWorker_Factory create(Provider<SyncRepository> syncProvider,
      Provider<AuthRepository> authProvider) {
    return new DailyReportWorker_Factory(syncProvider, authProvider);
  }

  public static DailyReportWorker newInstance(Context context, WorkerParameters params,
      SyncRepository sync, AuthRepository auth) {
    return new DailyReportWorker(context, params, sync, auth);
  }
}
