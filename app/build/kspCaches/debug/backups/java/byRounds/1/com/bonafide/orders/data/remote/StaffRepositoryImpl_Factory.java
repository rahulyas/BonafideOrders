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
public final class StaffRepositoryImpl_Factory implements Factory<StaffRepositoryImpl> {
  private final Provider<ApiService> apiProvider;

  public StaffRepositoryImpl_Factory(Provider<ApiService> apiProvider) {
    this.apiProvider = apiProvider;
  }

  @Override
  public StaffRepositoryImpl get() {
    return newInstance(apiProvider.get());
  }

  public static StaffRepositoryImpl_Factory create(Provider<ApiService> apiProvider) {
    return new StaffRepositoryImpl_Factory(apiProvider);
  }

  public static StaffRepositoryImpl newInstance(ApiService api) {
    return new StaffRepositoryImpl(api);
  }
}
