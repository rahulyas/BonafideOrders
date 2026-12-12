package com.bonafide.orders;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import com.bonafide.orders.data.export.ReportExporterImpl;
import com.bonafide.orders.data.local.BonafideDatabase;
import com.bonafide.orders.data.local.dao.BowlDao;
import com.bonafide.orders.data.local.dao.MenuDao;
import com.bonafide.orders.data.local.dao.OrderDao;
import com.bonafide.orders.data.remote.ApiAuthRepository;
import com.bonafide.orders.data.remote.SessionStore;
import com.bonafide.orders.data.remote.StaffRepositoryImpl;
import com.bonafide.orders.data.remote.SyncRepositoryImpl;
import com.bonafide.orders.data.remote.api.ApiService;
import com.bonafide.orders.data.repository.BowlRepositoryImpl;
import com.bonafide.orders.data.repository.MenuRepositoryImpl;
import com.bonafide.orders.data.repository.OrderRepositoryImpl;
import com.bonafide.orders.data.settings.SettingsRepositoryImpl;
import com.bonafide.orders.data.sync.DailyReportWorker;
import com.bonafide.orders.data.sync.DailyReportWorker_AssistedFactory;
import com.bonafide.orders.data.sync.SyncScheduler;
import com.bonafide.orders.data.sync.SyncWorker;
import com.bonafide.orders.data.sync.SyncWorker_AssistedFactory;
import com.bonafide.orders.di.DatabaseModule_ProvideBowlDaoFactory;
import com.bonafide.orders.di.DatabaseModule_ProvideDbFactory;
import com.bonafide.orders.di.DatabaseModule_ProvideMenuDaoFactory;
import com.bonafide.orders.di.DatabaseModule_ProvideOrderDaoFactory;
import com.bonafide.orders.di.NetworkModule_ProvideApiFactory;
import com.bonafide.orders.di.NetworkModule_ProvideGsonFactory;
import com.bonafide.orders.di.NetworkModule_ProvideOkHttpFactory;
import com.bonafide.orders.di.NetworkModule_ProvideRetrofitFactory;
import com.bonafide.orders.domain.report.BuildSalesReportUseCase;
import com.bonafide.orders.domain.usecase.AddItemsToOrderUseCase;
import com.bonafide.orders.domain.usecase.CreateStaffUseCase;
import com.bonafide.orders.domain.usecase.ExportOrderSlipUseCase;
import com.bonafide.orders.domain.usecase.ExportReportUseCase;
import com.bonafide.orders.domain.usecase.LogoutWithSyncUseCase;
import com.bonafide.orders.domain.usecase.ObserveActiveBowlsUseCase;
import com.bonafide.orders.domain.usecase.ObserveBowlSummariesUseCase;
import com.bonafide.orders.domain.usecase.ObserveMenuUseCase;
import com.bonafide.orders.domain.usecase.ObserveOrderUseCase;
import com.bonafide.orders.domain.usecase.ObserveOrdersBetweenUseCase;
import com.bonafide.orders.domain.usecase.ObserveOrdersUseCase;
import com.bonafide.orders.domain.usecase.ObservePendingSyncUseCase;
import com.bonafide.orders.domain.usecase.ObserveReportEmailsUseCase;
import com.bonafide.orders.domain.usecase.ObserveStaffUseCase;
import com.bonafide.orders.domain.usecase.ObserveThemeModeUseCase;
import com.bonafide.orders.domain.usecase.PlaceOrderUseCase;
import com.bonafide.orders.domain.usecase.SeedMenuUseCase;
import com.bonafide.orders.domain.usecase.SetReportEmailsUseCase;
import com.bonafide.orders.domain.usecase.SetStaffActiveUseCase;
import com.bonafide.orders.domain.usecase.SetThemeModeUseCase;
import com.bonafide.orders.domain.usecase.SignInUseCase;
import com.bonafide.orders.domain.usecase.StartBowlBatchUseCase;
import com.bonafide.orders.domain.usecase.SyncNowUseCase;
import com.bonafide.orders.domain.usecase.UpdateOrderStatusUseCase;
import com.bonafide.orders.domain.usecase.UpdateStaffPermissionsUseCase;
import com.bonafide.orders.presentation.bowls.BowlsViewModel;
import com.bonafide.orders.presentation.bowls.BowlsViewModel_HiltModules;
import com.bonafide.orders.presentation.login.LoginViewModel;
import com.bonafide.orders.presentation.login.LoginViewModel_HiltModules;
import com.bonafide.orders.presentation.navigation.MainViewModel;
import com.bonafide.orders.presentation.navigation.MainViewModel_HiltModules;
import com.bonafide.orders.presentation.neworder.NewOrderViewModel;
import com.bonafide.orders.presentation.neworder.NewOrderViewModel_HiltModules;
import com.bonafide.orders.presentation.orders.OrderDetailViewModel;
import com.bonafide.orders.presentation.orders.OrderDetailViewModel_HiltModules;
import com.bonafide.orders.presentation.orders.OrdersViewModel;
import com.bonafide.orders.presentation.orders.OrdersViewModel_HiltModules;
import com.bonafide.orders.presentation.reports.ReportsViewModel;
import com.bonafide.orders.presentation.reports.ReportsViewModel_HiltModules;
import com.bonafide.orders.presentation.settings.SettingsViewModel;
import com.bonafide.orders.presentation.settings.SettingsViewModel_HiltModules;
import com.bonafide.orders.presentation.staff.StaffViewModel;
import com.bonafide.orders.presentation.staff.StaffViewModel_HiltModules;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.gson.Gson;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.IdentifierNameString;
import dagger.internal.KeepFieldType;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SingleCheck;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;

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
public final class DaggerBonafideApp_HiltComponents_SingletonC {
  private DaggerBonafideApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public BonafideApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements BonafideApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public BonafideApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements BonafideApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public BonafideApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements BonafideApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public BonafideApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements BonafideApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public BonafideApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements BonafideApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public BonafideApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements BonafideApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public BonafideApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements BonafideApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public BonafideApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends BonafideApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends BonafideApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends BonafideApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends BonafideApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(ImmutableMap.<String, Boolean>builderWithExpectedSize(9).put(LazyClassKeyProvider.com_bonafide_orders_presentation_bowls_BowlsViewModel, BowlsViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_bonafide_orders_presentation_login_LoginViewModel, LoginViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_bonafide_orders_presentation_navigation_MainViewModel, MainViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_bonafide_orders_presentation_neworder_NewOrderViewModel, NewOrderViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_bonafide_orders_presentation_orders_OrderDetailViewModel, OrderDetailViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_bonafide_orders_presentation_orders_OrdersViewModel, OrdersViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_bonafide_orders_presentation_reports_ReportsViewModel, ReportsViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_bonafide_orders_presentation_settings_SettingsViewModel, SettingsViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_bonafide_orders_presentation_staff_StaffViewModel, StaffViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_bonafide_orders_presentation_bowls_BowlsViewModel = "com.bonafide.orders.presentation.bowls.BowlsViewModel";

      static String com_bonafide_orders_presentation_orders_OrderDetailViewModel = "com.bonafide.orders.presentation.orders.OrderDetailViewModel";

      static String com_bonafide_orders_presentation_orders_OrdersViewModel = "com.bonafide.orders.presentation.orders.OrdersViewModel";

      static String com_bonafide_orders_presentation_neworder_NewOrderViewModel = "com.bonafide.orders.presentation.neworder.NewOrderViewModel";

      static String com_bonafide_orders_presentation_login_LoginViewModel = "com.bonafide.orders.presentation.login.LoginViewModel";

      static String com_bonafide_orders_presentation_navigation_MainViewModel = "com.bonafide.orders.presentation.navigation.MainViewModel";

      static String com_bonafide_orders_presentation_staff_StaffViewModel = "com.bonafide.orders.presentation.staff.StaffViewModel";

      static String com_bonafide_orders_presentation_reports_ReportsViewModel = "com.bonafide.orders.presentation.reports.ReportsViewModel";

      static String com_bonafide_orders_presentation_settings_SettingsViewModel = "com.bonafide.orders.presentation.settings.SettingsViewModel";

      @KeepFieldType
      BowlsViewModel com_bonafide_orders_presentation_bowls_BowlsViewModel2;

      @KeepFieldType
      OrderDetailViewModel com_bonafide_orders_presentation_orders_OrderDetailViewModel2;

      @KeepFieldType
      OrdersViewModel com_bonafide_orders_presentation_orders_OrdersViewModel2;

      @KeepFieldType
      NewOrderViewModel com_bonafide_orders_presentation_neworder_NewOrderViewModel2;

      @KeepFieldType
      LoginViewModel com_bonafide_orders_presentation_login_LoginViewModel2;

      @KeepFieldType
      MainViewModel com_bonafide_orders_presentation_navigation_MainViewModel2;

      @KeepFieldType
      StaffViewModel com_bonafide_orders_presentation_staff_StaffViewModel2;

      @KeepFieldType
      ReportsViewModel com_bonafide_orders_presentation_reports_ReportsViewModel2;

      @KeepFieldType
      SettingsViewModel com_bonafide_orders_presentation_settings_SettingsViewModel2;
    }
  }

  private static final class ViewModelCImpl extends BonafideApp_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<BowlsViewModel> bowlsViewModelProvider;

    private Provider<LoginViewModel> loginViewModelProvider;

    private Provider<MainViewModel> mainViewModelProvider;

    private Provider<NewOrderViewModel> newOrderViewModelProvider;

    private Provider<OrderDetailViewModel> orderDetailViewModelProvider;

    private Provider<OrdersViewModel> ordersViewModelProvider;

    private Provider<ReportsViewModel> reportsViewModelProvider;

    private Provider<SettingsViewModel> settingsViewModelProvider;

    private Provider<StaffViewModel> staffViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    private ObserveBowlSummariesUseCase observeBowlSummariesUseCase() {
      return new ObserveBowlSummariesUseCase(singletonCImpl.bowlRepositoryImplProvider.get());
    }

    private ObserveOrdersBetweenUseCase observeOrdersBetweenUseCase() {
      return new ObserveOrdersBetweenUseCase(singletonCImpl.orderRepositoryImplProvider.get());
    }

    private StartBowlBatchUseCase startBowlBatchUseCase() {
      return new StartBowlBatchUseCase(singletonCImpl.bowlRepositoryImplProvider.get());
    }

    private SignInUseCase signInUseCase() {
      return new SignInUseCase(singletonCImpl.apiAuthRepositoryProvider.get());
    }

    private ObserveThemeModeUseCase observeThemeModeUseCase() {
      return new ObserveThemeModeUseCase(singletonCImpl.settingsRepositoryImplProvider.get());
    }

    private ObserveMenuUseCase observeMenuUseCase() {
      return new ObserveMenuUseCase(singletonCImpl.menuRepositoryImplProvider.get());
    }

    private ObserveOrderUseCase observeOrderUseCase() {
      return new ObserveOrderUseCase(singletonCImpl.orderRepositoryImplProvider.get());
    }

    private PlaceOrderUseCase placeOrderUseCase() {
      return new PlaceOrderUseCase(singletonCImpl.orderRepositoryImplProvider.get());
    }

    private AddItemsToOrderUseCase addItemsToOrderUseCase() {
      return new AddItemsToOrderUseCase(singletonCImpl.orderRepositoryImplProvider.get());
    }

    private UpdateOrderStatusUseCase updateOrderStatusUseCase() {
      return new UpdateOrderStatusUseCase(singletonCImpl.orderRepositoryImplProvider.get());
    }

    private ExportOrderSlipUseCase exportOrderSlipUseCase() {
      return new ExportOrderSlipUseCase(singletonCImpl.reportExporterImplProvider.get());
    }

    private ObserveOrdersUseCase observeOrdersUseCase() {
      return new ObserveOrdersUseCase(singletonCImpl.orderRepositoryImplProvider.get());
    }

    private ObservePendingSyncUseCase observePendingSyncUseCase() {
      return new ObservePendingSyncUseCase(singletonCImpl.syncRepositoryImplProvider.get());
    }

    private ObserveActiveBowlsUseCase observeActiveBowlsUseCase() {
      return new ObserveActiveBowlsUseCase(singletonCImpl.bowlRepositoryImplProvider.get());
    }

    private ObserveReportEmailsUseCase observeReportEmailsUseCase() {
      return new ObserveReportEmailsUseCase(singletonCImpl.settingsRepositoryImplProvider.get());
    }

    private ExportReportUseCase exportReportUseCase() {
      return new ExportReportUseCase(singletonCImpl.reportExporterImplProvider.get());
    }

    private SetThemeModeUseCase setThemeModeUseCase() {
      return new SetThemeModeUseCase(singletonCImpl.settingsRepositoryImplProvider.get());
    }

    private SetReportEmailsUseCase setReportEmailsUseCase() {
      return new SetReportEmailsUseCase(singletonCImpl.settingsRepositoryImplProvider.get());
    }

    private SyncNowUseCase syncNowUseCase() {
      return new SyncNowUseCase(singletonCImpl.syncRepositoryImplProvider.get());
    }

    private LogoutWithSyncUseCase logoutWithSyncUseCase() {
      return new LogoutWithSyncUseCase(singletonCImpl.apiAuthRepositoryProvider.get(), singletonCImpl.syncRepositoryImplProvider.get());
    }

    private ObserveStaffUseCase observeStaffUseCase() {
      return new ObserveStaffUseCase(singletonCImpl.staffRepositoryImplProvider.get());
    }

    private CreateStaffUseCase createStaffUseCase() {
      return new CreateStaffUseCase(singletonCImpl.staffRepositoryImplProvider.get());
    }

    private UpdateStaffPermissionsUseCase updateStaffPermissionsUseCase() {
      return new UpdateStaffPermissionsUseCase(singletonCImpl.staffRepositoryImplProvider.get());
    }

    private SetStaffActiveUseCase setStaffActiveUseCase() {
      return new SetStaffActiveUseCase(singletonCImpl.staffRepositoryImplProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.bowlsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.loginViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.mainViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.newOrderViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.orderDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.ordersViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.reportsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.staffViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(ImmutableMap.<String, javax.inject.Provider<ViewModel>>builderWithExpectedSize(9).put(LazyClassKeyProvider.com_bonafide_orders_presentation_bowls_BowlsViewModel, ((Provider) bowlsViewModelProvider)).put(LazyClassKeyProvider.com_bonafide_orders_presentation_login_LoginViewModel, ((Provider) loginViewModelProvider)).put(LazyClassKeyProvider.com_bonafide_orders_presentation_navigation_MainViewModel, ((Provider) mainViewModelProvider)).put(LazyClassKeyProvider.com_bonafide_orders_presentation_neworder_NewOrderViewModel, ((Provider) newOrderViewModelProvider)).put(LazyClassKeyProvider.com_bonafide_orders_presentation_orders_OrderDetailViewModel, ((Provider) orderDetailViewModelProvider)).put(LazyClassKeyProvider.com_bonafide_orders_presentation_orders_OrdersViewModel, ((Provider) ordersViewModelProvider)).put(LazyClassKeyProvider.com_bonafide_orders_presentation_reports_ReportsViewModel, ((Provider) reportsViewModelProvider)).put(LazyClassKeyProvider.com_bonafide_orders_presentation_settings_SettingsViewModel, ((Provider) settingsViewModelProvider)).put(LazyClassKeyProvider.com_bonafide_orders_presentation_staff_StaffViewModel, ((Provider) staffViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return ImmutableMap.<Class<?>, Object>of();
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_bonafide_orders_presentation_bowls_BowlsViewModel = "com.bonafide.orders.presentation.bowls.BowlsViewModel";

      static String com_bonafide_orders_presentation_settings_SettingsViewModel = "com.bonafide.orders.presentation.settings.SettingsViewModel";

      static String com_bonafide_orders_presentation_neworder_NewOrderViewModel = "com.bonafide.orders.presentation.neworder.NewOrderViewModel";

      static String com_bonafide_orders_presentation_orders_OrdersViewModel = "com.bonafide.orders.presentation.orders.OrdersViewModel";

      static String com_bonafide_orders_presentation_orders_OrderDetailViewModel = "com.bonafide.orders.presentation.orders.OrderDetailViewModel";

      static String com_bonafide_orders_presentation_navigation_MainViewModel = "com.bonafide.orders.presentation.navigation.MainViewModel";

      static String com_bonafide_orders_presentation_staff_StaffViewModel = "com.bonafide.orders.presentation.staff.StaffViewModel";

      static String com_bonafide_orders_presentation_reports_ReportsViewModel = "com.bonafide.orders.presentation.reports.ReportsViewModel";

      static String com_bonafide_orders_presentation_login_LoginViewModel = "com.bonafide.orders.presentation.login.LoginViewModel";

      @KeepFieldType
      BowlsViewModel com_bonafide_orders_presentation_bowls_BowlsViewModel2;

      @KeepFieldType
      SettingsViewModel com_bonafide_orders_presentation_settings_SettingsViewModel2;

      @KeepFieldType
      NewOrderViewModel com_bonafide_orders_presentation_neworder_NewOrderViewModel2;

      @KeepFieldType
      OrdersViewModel com_bonafide_orders_presentation_orders_OrdersViewModel2;

      @KeepFieldType
      OrderDetailViewModel com_bonafide_orders_presentation_orders_OrderDetailViewModel2;

      @KeepFieldType
      MainViewModel com_bonafide_orders_presentation_navigation_MainViewModel2;

      @KeepFieldType
      StaffViewModel com_bonafide_orders_presentation_staff_StaffViewModel2;

      @KeepFieldType
      ReportsViewModel com_bonafide_orders_presentation_reports_ReportsViewModel2;

      @KeepFieldType
      LoginViewModel com_bonafide_orders_presentation_login_LoginViewModel2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.bonafide.orders.presentation.bowls.BowlsViewModel 
          return (T) new BowlsViewModel(viewModelCImpl.observeBowlSummariesUseCase(), viewModelCImpl.observeOrdersBetweenUseCase(), viewModelCImpl.startBowlBatchUseCase(), singletonCImpl.apiAuthRepositoryProvider.get());

          case 1: // com.bonafide.orders.presentation.login.LoginViewModel 
          return (T) new LoginViewModel(viewModelCImpl.signInUseCase());

          case 2: // com.bonafide.orders.presentation.navigation.MainViewModel 
          return (T) new MainViewModel(singletonCImpl.apiAuthRepositoryProvider.get(), viewModelCImpl.observeThemeModeUseCase());

          case 3: // com.bonafide.orders.presentation.neworder.NewOrderViewModel 
          return (T) new NewOrderViewModel(viewModelCImpl.savedStateHandle, viewModelCImpl.observeMenuUseCase(), viewModelCImpl.observeOrderUseCase(), viewModelCImpl.placeOrderUseCase(), viewModelCImpl.addItemsToOrderUseCase(), singletonCImpl.apiAuthRepositoryProvider.get());

          case 4: // com.bonafide.orders.presentation.orders.OrderDetailViewModel 
          return (T) new OrderDetailViewModel(viewModelCImpl.savedStateHandle, viewModelCImpl.observeOrderUseCase(), singletonCImpl.apiAuthRepositoryProvider.get(), viewModelCImpl.updateOrderStatusUseCase(), viewModelCImpl.exportOrderSlipUseCase());

          case 5: // com.bonafide.orders.presentation.orders.OrdersViewModel 
          return (T) new OrdersViewModel(viewModelCImpl.observeOrdersUseCase(), viewModelCImpl.observePendingSyncUseCase());

          case 6: // com.bonafide.orders.presentation.reports.ReportsViewModel 
          return (T) new ReportsViewModel(viewModelCImpl.observeOrdersBetweenUseCase(), viewModelCImpl.observeMenuUseCase(), viewModelCImpl.observeActiveBowlsUseCase(), viewModelCImpl.observeReportEmailsUseCase(), new BuildSalesReportUseCase(), viewModelCImpl.exportReportUseCase(), singletonCImpl.apiAuthRepositoryProvider.get());

          case 7: // com.bonafide.orders.presentation.settings.SettingsViewModel 
          return (T) new SettingsViewModel(singletonCImpl.apiAuthRepositoryProvider.get(), viewModelCImpl.observeThemeModeUseCase(), viewModelCImpl.observeReportEmailsUseCase(), viewModelCImpl.observePendingSyncUseCase(), viewModelCImpl.setThemeModeUseCase(), viewModelCImpl.setReportEmailsUseCase(), viewModelCImpl.syncNowUseCase(), viewModelCImpl.logoutWithSyncUseCase());

          case 8: // com.bonafide.orders.presentation.staff.StaffViewModel 
          return (T) new StaffViewModel(viewModelCImpl.observeStaffUseCase(), viewModelCImpl.createStaffUseCase(), viewModelCImpl.updateStaffPermissionsUseCase(), viewModelCImpl.setStaffActiveUseCase());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends BonafideApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends BonafideApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends BonafideApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<Gson> provideGsonProvider;

    private Provider<SessionStore> sessionStoreProvider;

    private Provider<OkHttpClient> provideOkHttpProvider;

    private Provider<Retrofit> provideRetrofitProvider;

    private Provider<ApiService> provideApiProvider;

    private Provider<ApiAuthRepository> apiAuthRepositoryProvider;

    private Provider<SettingsRepositoryImpl> settingsRepositoryImplProvider;

    private Provider<BonafideDatabase> provideDbProvider;

    private Provider<SyncRepositoryImpl> syncRepositoryImplProvider;

    private Provider<DailyReportWorker_AssistedFactory> dailyReportWorker_AssistedFactoryProvider;

    private Provider<SyncWorker_AssistedFactory> syncWorker_AssistedFactoryProvider;

    private Provider<MenuRepositoryImpl> menuRepositoryImplProvider;

    private Provider<SyncScheduler> syncSchedulerProvider;

    private Provider<BowlRepositoryImpl> bowlRepositoryImplProvider;

    private Provider<OrderRepositoryImpl> orderRepositoryImplProvider;

    private Provider<ReportExporterImpl> reportExporterImplProvider;

    private Provider<StaffRepositoryImpl> staffRepositoryImplProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private OrderDao orderDao() {
      return DatabaseModule_ProvideOrderDaoFactory.provideOrderDao(provideDbProvider.get());
    }

    private BowlDao bowlDao() {
      return DatabaseModule_ProvideBowlDaoFactory.provideBowlDao(provideDbProvider.get());
    }

    private Map<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>> mapOfStringAndProviderOfWorkerAssistedFactoryOf(
        ) {
      return ImmutableMap.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>of("com.bonafide.orders.data.sync.DailyReportWorker", ((Provider) dailyReportWorker_AssistedFactoryProvider), "com.bonafide.orders.data.sync.SyncWorker", ((Provider) syncWorker_AssistedFactoryProvider));
    }

    private HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(mapOfStringAndProviderOfWorkerAssistedFactoryOf());
    }

    private MenuDao menuDao() {
      return DatabaseModule_ProvideMenuDaoFactory.provideMenuDao(provideDbProvider.get());
    }

    private SeedMenuUseCase seedMenuUseCase() {
      return new SeedMenuUseCase(menuRepositoryImplProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideGsonProvider = DoubleCheck.provider(new SwitchingProvider<Gson>(singletonCImpl, 6));
      this.sessionStoreProvider = DoubleCheck.provider(new SwitchingProvider<SessionStore>(singletonCImpl, 5));
      this.provideOkHttpProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(singletonCImpl, 4));
      this.provideRetrofitProvider = DoubleCheck.provider(new SwitchingProvider<Retrofit>(singletonCImpl, 3));
      this.provideApiProvider = DoubleCheck.provider(new SwitchingProvider<ApiService>(singletonCImpl, 2));
      this.apiAuthRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ApiAuthRepository>(singletonCImpl, 7));
      this.settingsRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<SettingsRepositoryImpl>(singletonCImpl, 8));
      this.provideDbProvider = DoubleCheck.provider(new SwitchingProvider<BonafideDatabase>(singletonCImpl, 9));
      this.syncRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<SyncRepositoryImpl>(singletonCImpl, 1));
      this.dailyReportWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<DailyReportWorker_AssistedFactory>(singletonCImpl, 0));
      this.syncWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<SyncWorker_AssistedFactory>(singletonCImpl, 10));
      this.menuRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<MenuRepositoryImpl>(singletonCImpl, 11));
      this.syncSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<SyncScheduler>(singletonCImpl, 12));
      this.bowlRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<BowlRepositoryImpl>(singletonCImpl, 13));
      this.orderRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<OrderRepositoryImpl>(singletonCImpl, 14));
      this.reportExporterImplProvider = DoubleCheck.provider(new SwitchingProvider<ReportExporterImpl>(singletonCImpl, 15));
      this.staffRepositoryImplProvider = DoubleCheck.provider(new SwitchingProvider<StaffRepositoryImpl>(singletonCImpl, 16));
    }

    @Override
    public void injectBonafideApp(BonafideApp bonafideApp) {
      injectBonafideApp2(bonafideApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    @CanIgnoreReturnValue
    private BonafideApp injectBonafideApp2(BonafideApp instance) {
      BonafideApp_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      BonafideApp_MembersInjector.injectSeedMenu(instance, seedMenuUseCase());
      BonafideApp_MembersInjector.injectAuth(instance, apiAuthRepositoryProvider.get());
      BonafideApp_MembersInjector.injectSync(instance, syncRepositoryImplProvider.get());
      BonafideApp_MembersInjector.injectScheduler(instance, syncSchedulerProvider.get());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.bonafide.orders.data.sync.DailyReportWorker_AssistedFactory 
          return (T) new DailyReportWorker_AssistedFactory() {
            @Override
            public DailyReportWorker create(Context context, WorkerParameters params) {
              return new DailyReportWorker(context, params, singletonCImpl.syncRepositoryImplProvider.get(), singletonCImpl.apiAuthRepositoryProvider.get());
            }
          };

          case 1: // com.bonafide.orders.data.remote.SyncRepositoryImpl 
          return (T) new SyncRepositoryImpl(singletonCImpl.provideApiProvider.get(), singletonCImpl.sessionStoreProvider.get(), singletonCImpl.apiAuthRepositoryProvider.get(), singletonCImpl.settingsRepositoryImplProvider.get(), singletonCImpl.provideDbProvider.get(), singletonCImpl.orderDao(), singletonCImpl.bowlDao());

          case 2: // com.bonafide.orders.data.remote.api.ApiService 
          return (T) NetworkModule_ProvideApiFactory.provideApi(singletonCImpl.provideRetrofitProvider.get());

          case 3: // retrofit2.Retrofit 
          return (T) NetworkModule_ProvideRetrofitFactory.provideRetrofit(singletonCImpl.provideOkHttpProvider.get(), singletonCImpl.provideGsonProvider.get());

          case 4: // okhttp3.OkHttpClient 
          return (T) NetworkModule_ProvideOkHttpFactory.provideOkHttp(singletonCImpl.sessionStoreProvider.get());

          case 5: // com.bonafide.orders.data.remote.SessionStore 
          return (T) new SessionStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.provideGsonProvider.get());

          case 6: // com.google.gson.Gson 
          return (T) NetworkModule_ProvideGsonFactory.provideGson();

          case 7: // com.bonafide.orders.data.remote.ApiAuthRepository 
          return (T) new ApiAuthRepository(singletonCImpl.provideApiProvider.get(), singletonCImpl.sessionStoreProvider.get());

          case 8: // com.bonafide.orders.data.settings.SettingsRepositoryImpl 
          return (T) new SettingsRepositoryImpl(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.provideApiProvider.get());

          case 9: // com.bonafide.orders.data.local.BonafideDatabase 
          return (T) DatabaseModule_ProvideDbFactory.provideDb(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 10: // com.bonafide.orders.data.sync.SyncWorker_AssistedFactory 
          return (T) new SyncWorker_AssistedFactory() {
            @Override
            public SyncWorker create(Context context2, WorkerParameters params2) {
              return new SyncWorker(context2, params2, singletonCImpl.syncRepositoryImplProvider.get());
            }
          };

          case 11: // com.bonafide.orders.data.repository.MenuRepositoryImpl 
          return (T) new MenuRepositoryImpl(singletonCImpl.menuDao());

          case 12: // com.bonafide.orders.data.sync.SyncScheduler 
          return (T) new SyncScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 13: // com.bonafide.orders.data.repository.BowlRepositoryImpl 
          return (T) new BowlRepositoryImpl(singletonCImpl.provideDbProvider.get(), singletonCImpl.bowlDao(), singletonCImpl.syncSchedulerProvider.get());

          case 14: // com.bonafide.orders.data.repository.OrderRepositoryImpl 
          return (T) new OrderRepositoryImpl(singletonCImpl.provideDbProvider.get(), singletonCImpl.orderDao(), singletonCImpl.bowlDao(), singletonCImpl.syncSchedulerProvider.get());

          case 15: // com.bonafide.orders.data.export.ReportExporterImpl 
          return (T) new ReportExporterImpl(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 16: // com.bonafide.orders.data.remote.StaffRepositoryImpl 
          return (T) new StaffRepositoryImpl(singletonCImpl.provideApiProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
