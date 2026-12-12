package com.bonafide.orders.presentation.neworder;

import androidx.lifecycle.SavedStateHandle;
import com.bonafide.orders.domain.repository.AuthRepository;
import com.bonafide.orders.domain.usecase.AddItemsToOrderUseCase;
import com.bonafide.orders.domain.usecase.ObserveMenuUseCase;
import com.bonafide.orders.domain.usecase.ObserveOrderUseCase;
import com.bonafide.orders.domain.usecase.PlaceOrderUseCase;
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
public final class NewOrderViewModel_Factory implements Factory<NewOrderViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<ObserveMenuUseCase> observeMenuProvider;

  private final Provider<ObserveOrderUseCase> observeOrderProvider;

  private final Provider<PlaceOrderUseCase> placeOrderProvider;

  private final Provider<AddItemsToOrderUseCase> addItemsProvider;

  private final Provider<AuthRepository> authProvider;

  public NewOrderViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<ObserveMenuUseCase> observeMenuProvider,
      Provider<ObserveOrderUseCase> observeOrderProvider,
      Provider<PlaceOrderUseCase> placeOrderProvider,
      Provider<AddItemsToOrderUseCase> addItemsProvider, Provider<AuthRepository> authProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.observeMenuProvider = observeMenuProvider;
    this.observeOrderProvider = observeOrderProvider;
    this.placeOrderProvider = placeOrderProvider;
    this.addItemsProvider = addItemsProvider;
    this.authProvider = authProvider;
  }

  @Override
  public NewOrderViewModel get() {
    return newInstance(savedStateHandleProvider.get(), observeMenuProvider.get(), observeOrderProvider.get(), placeOrderProvider.get(), addItemsProvider.get(), authProvider.get());
  }

  public static NewOrderViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<ObserveMenuUseCase> observeMenuProvider,
      Provider<ObserveOrderUseCase> observeOrderProvider,
      Provider<PlaceOrderUseCase> placeOrderProvider,
      Provider<AddItemsToOrderUseCase> addItemsProvider, Provider<AuthRepository> authProvider) {
    return new NewOrderViewModel_Factory(savedStateHandleProvider, observeMenuProvider, observeOrderProvider, placeOrderProvider, addItemsProvider, authProvider);
  }

  public static NewOrderViewModel newInstance(SavedStateHandle savedStateHandle,
      ObserveMenuUseCase observeMenu, ObserveOrderUseCase observeOrder,
      PlaceOrderUseCase placeOrder, AddItemsToOrderUseCase addItems, AuthRepository auth) {
    return new NewOrderViewModel(savedStateHandle, observeMenu, observeOrder, placeOrder, addItems, auth);
  }
}
