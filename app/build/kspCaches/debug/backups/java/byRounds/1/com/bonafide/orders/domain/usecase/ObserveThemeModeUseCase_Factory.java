package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.SettingsRepository;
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
public final class ObserveThemeModeUseCase_Factory implements Factory<ObserveThemeModeUseCase> {
  private final Provider<SettingsRepository> repoProvider;

  public ObserveThemeModeUseCase_Factory(Provider<SettingsRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ObserveThemeModeUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static ObserveThemeModeUseCase_Factory create(Provider<SettingsRepository> repoProvider) {
    return new ObserveThemeModeUseCase_Factory(repoProvider);
  }

  public static ObserveThemeModeUseCase newInstance(SettingsRepository repo) {
    return new ObserveThemeModeUseCase(repo);
  }
}
