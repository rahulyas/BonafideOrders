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
public final class SetReportEmailsUseCase_Factory implements Factory<SetReportEmailsUseCase> {
  private final Provider<SettingsRepository> repoProvider;

  public SetReportEmailsUseCase_Factory(Provider<SettingsRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public SetReportEmailsUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static SetReportEmailsUseCase_Factory create(Provider<SettingsRepository> repoProvider) {
    return new SetReportEmailsUseCase_Factory(repoProvider);
  }

  public static SetReportEmailsUseCase newInstance(SettingsRepository repo) {
    return new SetReportEmailsUseCase(repo);
  }
}
