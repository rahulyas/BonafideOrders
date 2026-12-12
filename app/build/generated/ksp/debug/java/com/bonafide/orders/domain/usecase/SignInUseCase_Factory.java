package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.AuthRepository;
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
public final class SignInUseCase_Factory implements Factory<SignInUseCase> {
  private final Provider<AuthRepository> authProvider;

  public SignInUseCase_Factory(Provider<AuthRepository> authProvider) {
    this.authProvider = authProvider;
  }

  @Override
  public SignInUseCase get() {
    return newInstance(authProvider.get());
  }

  public static SignInUseCase_Factory create(Provider<AuthRepository> authProvider) {
    return new SignInUseCase_Factory(authProvider);
  }

  public static SignInUseCase newInstance(AuthRepository auth) {
    return new SignInUseCase(auth);
  }
}
