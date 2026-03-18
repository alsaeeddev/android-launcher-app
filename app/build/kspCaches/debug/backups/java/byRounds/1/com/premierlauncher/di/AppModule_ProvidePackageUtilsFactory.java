package com.premierlauncher.di;

import android.content.Context;
import com.premierlauncher.utils.PackageUtils;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
    "cast"
})
public final class AppModule_ProvidePackageUtilsFactory implements Factory<PackageUtils> {
  private final Provider<Context> contextProvider;

  public AppModule_ProvidePackageUtilsFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PackageUtils get() {
    return providePackageUtils(contextProvider.get());
  }

  public static AppModule_ProvidePackageUtilsFactory create(Provider<Context> contextProvider) {
    return new AppModule_ProvidePackageUtilsFactory(contextProvider);
  }

  public static PackageUtils providePackageUtils(Context context) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePackageUtils(context));
  }
}
