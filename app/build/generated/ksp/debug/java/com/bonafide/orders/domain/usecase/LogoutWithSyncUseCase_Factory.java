package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.AuthRepository;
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
public final class LogoutWithSyncUseCase_Factory implements Factory<LogoutWithSyncUseCase> {
  private final Provider<AuthRepository> authProvider;

  private final Provider<SyncRepository> syncProvider;

  public LogoutWithSyncUseCase_Factory(Provider<AuthRepository> authProvider,
      Provider<SyncRepository> syncProvider) {
    this.authProvider = authProvider;
    this.syncProvider = syncProvider;
  }

  @Override
  public LogoutWithSyncUseCase get() {
    return newInstance(authProvider.get(), syncProvider.get());
  }

  public static LogoutWithSyncUseCase_Factory create(Provider<AuthRepository> authProvider,
      Provider<SyncRepository> syncProvider) {
    return new LogoutWithSyncUseCase_Factory(authProvider, syncProvider);
  }

  public static LogoutWithSyncUseCase newInstance(AuthRepository auth, SyncRepository sync) {
    return new LogoutWithSyncUseCase(auth, sync);
  }
}
