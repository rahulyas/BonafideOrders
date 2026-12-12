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
public final class UpdateOrderStatusUseCase_Factory implements Factory<UpdateOrderStatusUseCase> {
  private final Provider<OrderRepository> repoProvider;

  public UpdateOrderStatusUseCase_Factory(Provider<OrderRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public UpdateOrderStatusUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static UpdateOrderStatusUseCase_Factory create(Provider<OrderRepository> repoProvider) {
    return new UpdateOrderStatusUseCase_Factory(repoProvider);
  }

  public static UpdateOrderStatusUseCase newInstance(OrderRepository repo) {
    return new UpdateOrderStatusUseCase(repo);
  }
}
