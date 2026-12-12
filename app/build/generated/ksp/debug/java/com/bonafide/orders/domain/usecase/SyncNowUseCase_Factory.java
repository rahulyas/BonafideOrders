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
public final class SyncNowUseCase_Factory implements Factory<SyncNowUseCase> {
  private final Provider<SyncRepository> syncProvider;

  public SyncNowUseCase_Factory(Provider<SyncRepository> syncProvider) {
    this.syncProvider = syncProvider;
  }

  @Override
  public SyncNowUseCase get() {
    return newInstance(syncProvider.get());
  }

  public static SyncNowUseCase_Factory create(Provider<SyncRepository> syncProvider) {
    return new SyncNowUseCase_Factory(syncProvider);
  }

  public static SyncNowUseCase newInstance(SyncRepository sync) {
    return new SyncNowUseCase(sync);
  }
}
