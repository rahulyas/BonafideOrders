package com.bonafide.orders.presentation.navigation;

import com.bonafide.orders.domain.repository.AuthRepository;
import com.bonafide.orders.domain.usecase.ObserveThemeModeUseCase;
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
public final class MainViewModel_Factory implements Factory<MainViewModel> {
  private final Provider<AuthRepository> authProvider;

  private final Provider<ObserveThemeModeUseCase> observeThemeProvider;

  public MainViewModel_Factory(Provider<AuthRepository> authProvider,
      Provider<ObserveThemeModeUseCase> observeThemeProvider) {
    this.authProvider = authProvider;
    this.observeThemeProvider = observeThemeProvider;
  }

  @Override
  public MainViewModel get() {
    return newInstance(authProvider.get(), observeThemeProvider.get());
  }

  public static MainViewModel_Factory create(Provider<AuthRepository> authProvider,
      Provider<ObserveThemeModeUseCase> observeThemeProvider) {
    return new MainViewModel_Factory(authProvider, observeThemeProvider);
  }

  public static MainViewModel newInstance(AuthRepository auth,
      ObserveThemeModeUseCase observeTheme) {
    return new MainViewModel(auth, observeTheme);
  }
}
