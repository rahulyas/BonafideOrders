package com.bonafide.orders.presentation.staff;

import com.bonafide.orders.domain.usecase.CreateStaffUseCase;
import com.bonafide.orders.domain.usecase.ObserveStaffUseCase;
import com.bonafide.orders.domain.usecase.SetStaffActiveUseCase;
import com.bonafide.orders.domain.usecase.UpdateStaffPermissionsUseCase;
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
public final class StaffViewModel_Factory implements Factory<StaffViewModel> {
  private final Provider<ObserveStaffUseCase> observeStaffProvider;

  private final Provider<CreateStaffUseCase> createStaffProvider;

  private final Provider<UpdateStaffPermissionsUseCase> updatePermissionsProvider;

  private final Provider<SetStaffActiveUseCase> setActiveProvider;

  public StaffViewModel_Factory(Provider<ObserveStaffUseCase> observeStaffProvider,
      Provider<CreateStaffUseCase> createStaffProvider,
      Provider<UpdateStaffPermissionsUseCase> updatePermissionsProvider,
      Provider<SetStaffActiveUseCase> setActiveProvider) {
    this.observeStaffProvider = observeStaffProvider;
    this.createStaffProvider = createStaffProvider;
    this.updatePermissionsProvider = updatePermissionsProvider;
    this.setActiveProvider = setActiveProvider;
  }

  @Override
  public StaffViewModel get() {
    return newInstance(observeStaffProvider.get(), createStaffProvider.get(), updatePermissionsProvider.get(), setActiveProvider.get());
  }

  public static StaffViewModel_Factory create(Provider<ObserveStaffUseCase> observeStaffProvider,
      Provider<CreateStaffUseCase> createStaffProvider,
      Provider<UpdateStaffPermissionsUseCase> updatePermissionsProvider,
      Provider<SetStaffActiveUseCase> setActiveProvider) {
    return new StaffViewModel_Factory(observeStaffProvider, createStaffProvider, updatePermissionsProvider, setActiveProvider);
  }

  public static StaffViewModel newInstance(ObserveStaffUseCase observeStaff,
      CreateStaffUseCase createStaff, UpdateStaffPermissionsUseCase updatePermissions,
      SetStaffActiveUseCase setActive) {
    return new StaffViewModel(observeStaff, createStaff, updatePermissions, setActive);
  }
}
