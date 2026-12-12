package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.SyncRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ObservePendingSyncUseCase_Factory implements Factory<ObservePendingSyncUseCase> {
  private final Provider<SyncRepository> syncProvider;

  public ObservePendingSyncUseCase_Factory(Provider<SyncRepository> syncProvider) {
    this.syncProvider = syncProvider;
  }

  @Override
  public ObservePendingSyncUseCase get() {
    return newInstance(syncProvider.get());
  }

  public static ObservePendingSyncUseCase_Factory create(Provider<SyncRepository> syncProvider) {
    return new ObservePendingSyncUseCase_Factory(syncProvider);
  }

  public static ObservePendingSyncUseCase newInstance(SyncRepository sync) {
    return new ObservePendingSyncUseCase(sync);
  }
}
