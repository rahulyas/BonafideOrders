package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.MenuRepository;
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
public final class ObserveMenuUseCase_Factory implements Factory<ObserveMenuUseCase> {
  private final Provider<MenuRepository> repoProvider;

  public ObserveMenuUseCase_Factory(Provider<MenuRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ObserveMenuUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static ObserveMenuUseCase_Factory create(Provider<MenuRepository> repoProvider) {
    return new ObserveMenuUseCase_Factory(repoProvider);
  }

  public static ObserveMenuUseCase newInstance(MenuRepository repo) {
    return new ObserveMenuUseCase(repo);
  }
}
