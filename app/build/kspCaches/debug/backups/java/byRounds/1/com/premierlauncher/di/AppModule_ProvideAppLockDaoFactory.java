package com.premierlauncher.di;

import com.premierlauncher.data.database.AppLockDao;
import com.premierlauncher.data.database.LauncherDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
    "cast"
})
public final class AppModule_ProvideAppLockDaoFactory implements Factory<AppLockDao> {
  private final Provider<LauncherDatabase> dbProvider;

  public AppModule_ProvideAppLockDaoFactory(Provider<LauncherDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AppLockDao get() {
    return provideAppLockDao(dbProvider.get());
  }

  public static AppModule_ProvideAppLockDaoFactory create(Provider<LauncherDatabase> dbProvider) {
    return new AppModule_ProvideAppLockDaoFactory(dbProvider);
  }

  public static AppLockDao provideAppLockDao(LauncherDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideAppLockDao(db));
  }
}
