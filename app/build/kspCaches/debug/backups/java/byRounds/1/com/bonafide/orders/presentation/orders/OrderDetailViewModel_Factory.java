package com.bonafide.orders.presentation.orders;

import androidx.lifecycle.SavedStateHandle;
import com.bonafide.orders.domain.repository.AuthRepository;
import com.bonafide.orders.domain.usecase.ExportOrderSlipUseCase;
import com.bonafide.orders.domain.usecase.ObserveOrderUseCase;
import com.bonafide.orders.domain.usecase.UpdateOrderStatusUseCase;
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
public final class OrderDetailViewModel_Factory implements Factory<OrderDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<ObserveOrderUseCase> observeOrderProvider;

  private final Provider<AuthRepository> authProvider;

  private final Provider<UpdateOrderStatusUseCase> updateStatusProvider;

  private final Provider<ExportOrderSlipUseCase> exportSlipProvider;

  public OrderDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<ObserveOrderUseCase> observeOrderProvider, Provider<AuthRepository> authProvider,
      Provider<UpdateOrderStatusUseCase> updateStatusProvider,
      Provider<ExportOrderSlipUseCase> exportSlipProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.observeOrderProvider = observeOrderProvider;
    this.authProvider = authProvider;
    this.updateStatusProvider = updateStatusProvider;
    this.exportSlipProvider = exportSlipProvider;
  }

  @Override
  public OrderDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), observeOrderProvider.get(), authProvider.get(), updateStatusProvider.get(), exportSlipProvider.get());
  }

  public static OrderDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<ObserveOrderUseCase> observeOrderProvider, Provider<AuthRepository> authProvider,
      Provider<UpdateOrderStatusUseCase> updateStatusProvider,
      Provider<ExportOrderSlipUseCase> exportSlipProvider) {
    return new OrderDetailViewModel_Factory(savedStateHandleProvider, observeOrderProvider, authProvider, updateStatusProvider, exportSlipProvider);
  }

  public static OrderDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      ObserveOrderUseCase observeOrder, AuthRepository auth, UpdateOrderStatusUseCase updateStatus,
      ExportOrderSlipUseCase exportSlip) {
    return new OrderDetailViewModel(savedStateHandle, observeOrder, auth, updateStatus, exportSlip);
  }
}
