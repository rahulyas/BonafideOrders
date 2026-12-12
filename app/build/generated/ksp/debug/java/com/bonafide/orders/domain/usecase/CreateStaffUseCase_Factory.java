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
public final class CreateStaffUseCase_Factory implements Factory<CreateStaffUseCase> {
  private final Provider<StaffRepository> repoProvider;

  public CreateStaffUseCase_Factory(Provider<StaffRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public CreateStaffUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static CreateStaffUseCase_Factory create(Provider<StaffRepository> repoProvider) {
    return new CreateStaffUseCase_Factory(repoProvider);
  }

  public static CreateStaffUseCase newInstance(StaffRepository repo) {
    return new CreateStaffUseCase(repo);
  }
}
