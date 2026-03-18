package com.premierlauncher.gestures;

import android.content.Context;
import com.premierlauncher.utils.PackageUtils;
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
    "cast"
})
public final class GestureManager_Factory implements Factory<GestureManager> {
  private final Provider<Context> contextProvider;

  private final Provider<PackageUtils> packageUtilsProvider;

  public GestureManager_Factory(Provider<Context> contextProvider,
      Provider<PackageUtils> packageUtilsProvider) {
    this.contextProvider = contextProvider;
    this.packageUtilsProvider = packageUtilsProvider;
  }

  @Override
  public GestureManager get() {
    return newInstance(contextProvider.get(), packageUtilsProvider.get());
  }

  public static GestureManager_Factory create(Provider<Context> contextProvider,
      Provider<PackageUtils> packageUtilsProvider) {
    return new GestureManager_Factory(contextProvider, packageUtilsProvider);
  }

  public static GestureManager newInstance(Context context, PackageUtils packageUtils) {
    return new GestureManager(context, packageUtils);
  }
}
