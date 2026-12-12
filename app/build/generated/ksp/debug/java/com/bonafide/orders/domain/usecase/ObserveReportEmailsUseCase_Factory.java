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
public final class ObserveReportEmailsUseCase_Factory implements Factory<ObserveReportEmailsUseCase> {
  private final Provider<SettingsRepository> repoProvider;

  public ObserveReportEmailsUseCase_Factory(Provider<SettingsRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ObserveReportEmailsUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static ObserveReportEmailsUseCase_Factory create(
      Provider<SettingsRepository> repoProvider) {
    return new ObserveReportEmailsUseCase_Factory(repoProvider);
  }

  public static ObserveReportEmailsUseCase newInstance(SettingsRepository repo) {
    return new ObserveReportEmailsUseCase(repo);
  }
}
