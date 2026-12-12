package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.OrderRepository;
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
public final class PlaceOrderUseCase_Factory implements Factory<PlaceOrderUseCase> {
  private final Provider<OrderRepository> repoProvider;

  public PlaceOrderUseCase_Factory(Provider<OrderRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public PlaceOrderUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static PlaceOrderUseCase_Factory create(Provider<OrderRepository> repoProvider) {
    return new PlaceOrderUseCase_Factory(repoProvider);
  }

  public static PlaceOrderUseCase newInstance(OrderRepository repo) {
    return new PlaceOrderUseCase(repo);
  }
}
