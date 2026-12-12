package com.bonafide.orders.data.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class DailyReportWorker_AssistedFactory_Impl implements DailyReportWorker_AssistedFactory {
  private final DailyReportWorker_Factory delegateFactory;

  DailyReportWorker_AssistedFactory_Impl(DailyReportWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public DailyReportWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<DailyReportWorker_AssistedFactory> create(
      DailyReportWorker_Factory delegateFactory) {
    return InstanceFactory.create(new DailyReportWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<DailyReportWorker_AssistedFactory> createFactoryProvider(
      DailyReportWorker_Factory delegateFactory) {
    return InstanceFactory.create(new DailyReportWorker_AssistedFactory_Impl(delegateFactory));
  }
}
