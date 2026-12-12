package com.bonafide.orders.presentation.orders;

import com.bonafide.orders.domain.usecase.ObserveOrdersUseCase;
import com.bonafide.orders.domain.usecase.ObservePendingSyncUseCase;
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
public final class OrdersViewModel_Factory implements Factory<OrdersViewModel> {
  private final Provider<ObserveOrdersUseCase> observeOrdersProvider;

  private final Provider<ObservePendingSyncUseCase> observePendingProvider;

  public OrdersViewModel_Factory(Provider<ObserveOrdersUseCase> observeOrdersProvider,
      Provider<ObservePendingSyncUseCase> observePendingProvider) {
    this.observeOrdersProvider = observeOrdersProvider;
    this.observePendingProvider = observePendingProvider;
  }

  @Override
  public OrdersViewModel get() {
    return newInstance(observeOrdersProvider.get(), observePendingProvider.get());
  }

  public static OrdersViewModel_Factory create(Provider<ObserveOrdersUseCase> observeOrdersProvider,
      Provider<ObservePendingSyncUseCase> observePendingProvider) {
    return new OrdersViewModel_Factory(observeOrdersProvider, observePendingProvider);
  }

  public static OrdersViewModel newInstance(ObserveOrdersUseCase observeOrders,
      ObservePendingSyncUseCase observePending) {
    return new OrdersViewModel(observeOrders, observePending);
  }
}
