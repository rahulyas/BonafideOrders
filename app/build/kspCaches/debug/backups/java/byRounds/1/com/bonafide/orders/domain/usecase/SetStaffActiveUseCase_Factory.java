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
public final class SetStaffActiveUseCase_Factory implements Factory<SetStaffActiveUseCase> {
  private final Provider<StaffRepository> repoProvider;

  public SetStaffActiveUseCase_Factory(Provider<StaffRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public SetStaffActiveUseCase get() {
    return newInstance(repoProvider.get());
  }

  public static SetStaffActiveUseCase_Factory create(Provider<StaffRepository> repoProvider) {
    return new SetStaffActiveUseCase_Factory(repoProvider);
  }

  public static SetStaffActiveUseCase newInstance(StaffRepository repo) {
    return new SetStaffActiveUseCase(repo);
  }
}
