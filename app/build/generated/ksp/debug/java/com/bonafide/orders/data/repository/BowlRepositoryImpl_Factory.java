package com.bonafide.orders.data.repository;

import com.bonafide.orders.data.local.BonafideDatabase;
import com.bonafide.orders.data.local.dao.BowlDao;
import com.bonafide.orders.data.sync.SyncScheduler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class BowlRepositoryImpl_Factory implements Factory<BowlRepositoryImpl> {
  private final Provider<BonafideDatabase> dbProvider;

  private final Provider<BowlDao> daoProvider;

  private final Provider<SyncScheduler> schedulerProvider;

  public BowlRepositoryImpl_Factory(Provider<BonafideDatabase> dbProvider,
      Provider<BowlDao> daoProvider, Provider<SyncScheduler> schedulerProvider) {
    this.dbProvider = dbProvider;
    this.daoProvider = daoProvider;
    this.schedulerProvider = schedulerProvider;
  }

  @Override
  public BowlRepositoryImpl get() {
    return newInstance(dbProvider.get(), daoProvider.get(), schedulerProvider.get());
  }

  public static BowlRepositoryImpl_Factory create(Provider<BonafideDatabase> dbProvider,
      Provider<BowlDao> daoProvider, Provider<SyncScheduler> schedulerProvider) {
    return new BowlRepositoryImpl_Factory(dbProvider, daoProvider, schedulerProvider);
  }

  public static BowlRepositoryImpl newInstance(BonafideDatabase db, BowlDao dao,
      SyncScheduler scheduler) {
    return new BowlRepositoryImpl(db, dao, scheduler);
  }
}
