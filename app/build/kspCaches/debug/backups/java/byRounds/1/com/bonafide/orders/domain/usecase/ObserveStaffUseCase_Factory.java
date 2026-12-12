package com.bonafide.orders.domain.usecase;

import com.bonafide.orders.domain.repository.StaffRepository;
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
public final class ObserveStaffUseCase_Factory implements Factory<ObserveStaffUseCase> {
  private final Provider<StaffRepository> repoProvider;

  public ObserveStaffUseCase_Factory(Provider<StaffRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ObserveStaffUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static ObserveStaffUseCase_Factory create(Provider<StaffRepository> repoProvider) {
    return new ObserveStaffUseCase_Factory(repoProvider);
  }

  public static ObserveStaffUseCase newInstance(StaffRepository repo) {
    return new ObserveStaffUseCase(repo);
  }
}
