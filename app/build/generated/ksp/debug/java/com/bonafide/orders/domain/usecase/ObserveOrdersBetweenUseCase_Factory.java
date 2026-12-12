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
public final class ObserveOrdersBetweenUseCase_Factory implements Factory<ObserveOrdersBetweenUseCase> {
  private final Provider<OrderRepository> repoProvider;

  public ObserveOrdersBetweenUseCase_Factory(Provider<OrderRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ObserveOrdersBetweenUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static ObserveOrdersBetweenUseCase_Factory create(Provider<OrderRepository> repoProvider) {
    return new ObserveOrdersBetweenUseCase_Factory(repoProvider);
  }

  public static ObserveOrdersBetweenUseCase newInstance(OrderRepository repo) {
    return new ObserveOrdersBetweenUseCase(repo);
  }
}
