package com.bonafide.orders.data.repository;

import com.bonafide.orders.data.local.BonafideDatabase;
import com.bonafide.orders.data.local.dao.BowlDao;
import com.bonafide.orders.data.local.dao.OrderDao;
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
public final class OrderRepositoryImpl_Factory implements Factory<OrderRepositoryImpl> {
  private final Provider<BonafideDatabase> dbProvider;

  private final Provider<OrderDao> orderDaoProvider;

  private final Provider<BowlDao> bowlDaoProvider;

  private final Provider<SyncScheduler> schedulerProvider;

  public OrderRepositoryImpl_Factory(Provider<BonafideDatabase> dbProvider,
      Provider<OrderDao> orderDaoProvider, Provider<BowlDao> bowlDaoProvider,
      Provider<SyncScheduler> schedulerProvider) {
    this.dbProvider = dbProvider;
    this.orderDaoProvider = orderDaoProvider;
    this.bowlDaoProvider = bowlDaoProvider;
    this.schedulerProvider = schedulerProvider;
  }

  @Override
  public OrderRepositoryImpl get() {
    return newInstance(dbProvider.get(), orderDaoProvider.get(), bowlDaoProvider.get(), schedulerProvider.get());
  }

  public static OrderRepositoryImpl_Factory create(Provider<BonafideDatabase> dbProvider,
      Provider<OrderDao> orderDaoProvider, Provider<BowlDao> bowlDaoProvider,
      Provider<SyncScheduler> schedulerProvider) {
    return new OrderRepositoryImpl_Factory(dbProvider, orderDaoProvider, bowlDaoProvider, schedulerProvider);
  }

  public static OrderRepositoryImpl newInstance(BonafideDatabase db, OrderDao orderDao,
      BowlDao bowlDao, SyncScheduler scheduler) {
    return new OrderRepositoryImpl(db, orderDao, bowlDao, scheduler);
  }
}
