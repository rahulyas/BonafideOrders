package com.bonafide.orders.data.remote;

import com.bonafide.orders.data.remote.api.ApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class ApiAuthRepository_Factory implements Factory<ApiAuthRepository> {
  private final Provider<ApiService> apiProvider;

  private final Provider<SessionStore> sessionProvider;

  public ApiAuthRepository_Factory(Provider<ApiService> apiProvider,
      Provider<SessionStore> sessionProvider) {
    this.apiProvider = apiProvider;
    this.sessionProvider = sessionProvider;
  }

  @Override
  public ApiAuthRepository get() {
    return newInstance(apiProvider.get(), sessionProvider.get());
  }

  public static ApiAuthRepository_Factory create(Provider<ApiService> apiProvider,
      Provider<SessionStore> sessionProvider) {
    return new ApiAuthRepository_Factory(apiProvider, sessionProvider);
  }

  public static ApiAuthRepository newInstance(ApiService api, SessionStore session) {
    return new ApiAuthRepository(api, session);
  }
}
