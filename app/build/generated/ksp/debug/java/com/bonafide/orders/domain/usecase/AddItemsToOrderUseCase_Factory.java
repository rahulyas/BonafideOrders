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
public final class AddItemsToOrderUseCase_Factory implements Factory<AddItemsToOrderUseCase> {
  private final Provider<OrderRepository> repoProvider;

  public AddItemsToOrderUseCase_Factory(Provider<OrderRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public AddItemsToOrderUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static AddItemsToOrderUseCase_Factory create(Provider<OrderRepository> repoProvider) {
    return new AddItemsToOrderUseCase_Factory(repoProvider);
  }

  public static AddItemsToOrderUseCase newInstance(OrderRepository repo) {
    return new AddItemsToOrderUseCase(repo);
  }
}
