package com.premierlauncher.di;

import com.premierlauncher.data.database.DockDao;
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
public final class AppModule_ProvideDockDaoFactory implements Factory<DockDao> {
  private final Provider<LauncherDatabase> dbProvider;

  public AppModule_ProvideDockDaoFactory(Provider<LauncherDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public DockDao get() {
    return provideDockDao(dbProvider.get());
  }

  public static AppModule_ProvideDockDaoFactory create(Provider<LauncherDatabase> dbProvider) {
    return new AppModule_ProvideDockDaoFactory(dbProvider);
  }

  public static DockDao provideDockDao(LauncherDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideDockDao(db));
  }
}
