package com.bonafide.orders.presentation.settings;

import com.bonafide.orders.domain.repository.AuthRepository;
import com.bonafide.orders.domain.usecase.LogoutWithSyncUseCase;
import com.bonafide.orders.domain.usecase.ObservePendingSyncUseCase;
import com.bonafide.orders.domain.usecase.ObserveReportEmailsUseCase;
import com.bonafide.orders.domain.usecase.ObserveThemeModeUseCase;
import com.bonafide.orders.domain.usecase.SetReportEmailsUseCase;
import com.bonafide.orders.domain.usecase.SetThemeModeUseCase;
import com.bonafide.orders.domain.usecase.SyncNowUseCase;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<AuthRepository> authProvider;

  private final Provider<ObserveThemeModeUseCase> observeThemeProvider;

  private final Provider<ObserveReportEmailsUseCase> observeEmailsProvider;

  private final Provider<ObservePendingSyncUseCase> observePendingProvider;

  private final Provider<SetThemeModeUseCase> setThemeProvider;

  private final Provider<SetReportEmailsUseCase> setEmailsProvider;

  private final Provider<SyncNowUseCase> syncNowProvider;

  private final Provider<LogoutWithSyncUseCase> logoutWithSyncProvider;

  public SettingsViewModel_Factory(Provider<AuthRepository> authProvider,
      Provider<ObserveThemeModeUseCase> observeThemeProvider,
      Provider<ObserveReportEmailsUseCase> observeEmailsProvider,
      Provider<ObservePendingSyncUseCase> observePendingProvider,
      Provider<SetThemeModeUseCase> setThemeProvider,
      Provider<SetReportEmailsUseCase> setEmailsProvider, Provider<SyncNowUseCase> syncNowProvider,
      Provider<LogoutWithSyncUseCase> logoutWithSyncProvider) {
    this.authProvider = authProvider;
    this.observeThemeProvider = observeThemeProvider;
    this.observeEmailsProvider = observeEmailsProvider;
    this.observePendingProvider = observePendingProvider;
    this.setThemeProvider = setThemeProvider;
    this.setEmailsProvider = setEmailsProvider;
    this.syncNowProvider = syncNowProvider;
    this.logoutWithSyncProvider = logoutWithSyncProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(authProvider.get(), observeThemeProvider.get(), observeEmailsProvider.get(), observePendingProvider.get(), setThemeProvider.get(), setEmailsProvider.get(), syncNowProvider.get(), logoutWithSyncProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<AuthRepository> authProvider,
      Provider<ObserveThemeModeUseCase> observeThemeProvider,
      Provider<ObserveReportEmailsUseCase> observeEmailsProvider,
      Provider<ObservePendingSyncUseCase> observePendingProvider,
      Provider<SetThemeModeUseCase> setThemeProvider,
      Provider<SetReportEmailsUseCase> setEmailsProvider, Provider<SyncNowUseCase> syncNowProvider,
      Provider<LogoutWithSyncUseCase> logoutWithSyncProvider) {
    return new SettingsViewModel_Factory(authProvider, observeThemeProvider, observeEmailsProvider, observePendingProvider, setThemeProvider, setEmailsProvider, syncNowProvider, logoutWithSyncProvider);
  }

  public static SettingsViewModel newInstance(AuthRepository auth,
      ObserveThemeModeUseCase observeTheme, ObserveReportEmailsUseCase observeEmails,
      ObservePendingSyncUseCase observePending, SetThemeModeUseCase setTheme,
      SetReportEmailsUseCase setEmails, SyncNowUseCase syncNow,
      LogoutWithSyncUseCase logoutWithSync) {
    return new SettingsViewModel(auth, observeTheme, observeEmails, observePending, setTheme, setEmails, syncNow, logoutWithSync);
  }
}
