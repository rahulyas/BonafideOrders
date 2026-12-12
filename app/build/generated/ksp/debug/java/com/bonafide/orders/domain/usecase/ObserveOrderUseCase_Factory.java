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
public final class ObserveOrderUseCase_Factory implements Factory<ObserveOrderUseCase> {
  private final Provider<OrderRepository> repoProvider;

  public ObserveOrderUseCase_Factory(Provider<OrderRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ObserveOrderUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static ObserveOrderUseCase_Factory create(Provider<OrderRepository> repoProvider) {
    return new ObserveOrderUseCase_Factory(repoProvider);
  }

  public static ObserveOrderUseCase newInstance(OrderRepository repo) {
    return new ObserveOrderUseCase(repo);
  }
}
