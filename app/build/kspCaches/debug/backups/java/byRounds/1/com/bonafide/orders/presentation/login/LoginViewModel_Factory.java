package com.bonafide.orders.presentation.login;

import com.bonafide.orders.domain.usecase.SignInUseCase;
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
public final class LoginViewModel_Factory implements Factory<LoginViewModel> {
  private final Provider<SignInUseCase> signInProvider;

  public LoginViewModel_Factory(Provider<SignInUseCase> signInProvider) {
    this.signInProvider = signInProvider;
  }

  @Override
  public LoginViewModel get() {
    return newInstance(signInProvider.get());
  }

  public static LoginViewModel_Factory create(Provider<SignInUseCase> signInProvider) {
    return new LoginViewModel_Factory(signInProvider);
  }

  public static LoginViewModel newInstance(SignInUseCase signIn) {
    return new LoginViewModel(signIn);
  }
}
