package com.bonafide.orders;

import androidx.hilt.work.HiltWorkerFactory;
import com.bonafide.orders.data.sync.SyncScheduler;
import com.bonafide.orders.domain.repository.AuthRepository;
import com.bonafide.orders.domain.repository.SyncRepository;
import com.bonafide.orders.domain.usecase.SeedMenuUseCase;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class BonafideApp_MembersInjector implements MembersInjector<BonafideApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  private final Provider<SeedMenuUseCase> seedMenuProvider;

  private final Provider<AuthRepository> authProvider;

  private final Provider<SyncRepository> syncProvider;

  private final Provider<SyncScheduler> schedulerProvider;

  public BonafideApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider,
      Provider<SeedMenuUseCase> seedMenuProvider, Provider<AuthRepository> authProvider,
      Provider<SyncRepository> syncProvider, Provider<SyncScheduler> schedulerProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
    this.seedMenuProvider = seedMenuProvider;
    this.authProvider = authProvider;
    this.syncProvider = syncProvider;
    this.schedulerProvider = schedulerProvider;
  }

  public static MembersInjector<BonafideApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider, Provider<SeedMenuUseCase> seedMenuProvider,
      Provider<AuthRepository> authProvider, Provider<SyncRepository> syncProvider,
      Provider<SyncScheduler> schedulerProvider) {
    return new BonafideApp_MembersInjector(workerFactoryProvider, seedMenuProvider, authProvider, syncProvider, schedulerProvider);
  }

  @Override
  public void injectMembers(BonafideApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
    injectSeedMenu(instance, seedMenuProvider.get());
    injectAuth(instance, authProvider.get());
    injectSync(instance, syncProvider.get());
    injectScheduler(instance, schedulerProvider.get());
  }

  @InjectedFieldSignature("com.bonafide.orders.BonafideApp.workerFactory")
  public static void injectWorkerFactory(BonafideApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }

  @InjectedFieldSignature("com.bonafide.orders.BonafideApp.seedMenu")
  public static void injectSeedMenu(BonafideApp instance, SeedMenuUseCase seedMenu) {
    instance.seedMenu = seedMenu;
  }

  @InjectedFieldSignature("com.bonafide.orders.BonafideApp.auth")
  public static void injectAuth(BonafideApp instance, AuthRepository auth) {
    instance.auth = auth;
  }

  @InjectedFieldSignature("com.bonafide.orders.BonafideApp.sync")
  public static void injectSync(BonafideApp instance, SyncRepository sync) {
    instance.sync = sync;
  }

  @InjectedFieldSignature("com.bonafide.orders.BonafideApp.scheduler")
  public static void injectScheduler(BonafideApp instance, SyncScheduler scheduler) {
    instance.scheduler = scheduler;
  }
}
