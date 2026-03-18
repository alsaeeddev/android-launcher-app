package com.premierlauncher.di;

import com.premierlauncher.data.database.AppDao;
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
public final class AppModule_ProvideAppDaoFactory implements Factory<AppDao> {
  private final Provider<LauncherDatabase> dbProvider;

  public AppModule_ProvideAppDaoFactory(Provider<LauncherDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AppDao get() {
    return provideAppDao(dbProvider.get());
  }

  public static AppModule_ProvideAppDaoFactory create(Provider<LauncherDatabase> dbProvider) {
    return new AppModule_ProvideAppDaoFactory(dbProvider);
  }

  public static AppDao provideAppDao(LauncherDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideAppDao(db));
  }
}
