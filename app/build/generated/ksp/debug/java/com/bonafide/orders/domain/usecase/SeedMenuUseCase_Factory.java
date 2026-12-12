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
public final class SeedMenuUseCase_Factory implements Factory<SeedMenuUseCase> {
  private final Provider<MenuRepository> repoProvider;

  public SeedMenuUseCase_Factory(Provider<MenuRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public SeedMenuUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static SeedMenuUseCase_Factory create(Provider<MenuRepository> repoProvider) {
    return new SeedMenuUseCase_Factory(repoProvider);
  }

  public static SeedMenuUseCase newInstance(MenuRepository repo) {
    return new SeedMenuUseCase(repo);
  }
}
