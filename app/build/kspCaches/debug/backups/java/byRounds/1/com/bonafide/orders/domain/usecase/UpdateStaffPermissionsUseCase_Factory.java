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
public final class UpdateStaffPermissionsUseCase_Factory implements Factory<UpdateStaffPermissionsUseCase> {
  private final Provider<StaffRepository> repoProvider;

  public UpdateStaffPermissionsUseCase_Factory(Provider<StaffRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public UpdateStaffPermissionsUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static UpdateStaffPermissionsUseCase_Factory create(
      Provider<StaffRepository> repoProvider) {
    return new UpdateStaffPermissionsUseCase_Factory(repoProvider);
  }

  public static UpdateStaffPermissionsUseCase newInstance(StaffRepository repo) {
    return new UpdateStaffPermissionsUseCase(repo);
  }
}
