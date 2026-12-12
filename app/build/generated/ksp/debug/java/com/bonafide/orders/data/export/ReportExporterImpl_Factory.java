package com.bonafide.orders.data.export;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class ReportExporterImpl_Factory implements Factory<ReportExporterImpl> {
  private final Provider<Context> contextProvider;

  public ReportExporterImpl_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ReportExporterImpl get() {
    return newInstance(contextProvider.get());
  }

  public static ReportExporterImpl_Factory create(Provider<Context> contextProvider) {
    return new ReportExporterImpl_Factory(contextProvider);
  }

  public static ReportExporterImpl newInstance(Context context) {
    return new ReportExporterImpl(context);
  }
}
